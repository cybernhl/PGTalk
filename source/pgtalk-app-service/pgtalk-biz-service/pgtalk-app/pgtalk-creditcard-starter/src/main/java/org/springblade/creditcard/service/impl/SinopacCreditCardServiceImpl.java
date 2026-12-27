package org.springblade.creditcard.service.impl;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.ArrayUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.launch.constant.AppConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.creditcard.enums.CreditCardType;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.model.SinopacOrderVO;
import org.springblade.creditcard.props.SinopacCreditCardConfig;
import org.springblade.creditcard.service.CreditCardApiService;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 16:18
 */
@Slf4j
@Service
public class SinopacCreditCardServiceImpl implements CreditCardApiService {

    @Autowired
    private SinopacCreditCardConfig sinopacCreditCardConfig;

	@Autowired
	private Environment environment;

	public static final String[] TIME_OUT = {"918","919","921"};

	@Override
	public CreditCardType getType() {
		return CreditCardType.sinopac;
	}

	@Override
	public Result creditCardAuth(CreditCardAuthDTO cardAuthDTO) {
		cardAuthDTO.setUserIp(WebUtil.getIP());
		return sinopacCreditCardConfig.generateCreditCardPaymentAddress(cardAuthDTO);
	}

	@Override
	public Result refund(CreditCardAuthDTO dto) {
		Result<SinopacOrderVO> result = sinopacCreditCardConfig.queryOrder(dto);
		if (!result.isSuccess()) {
			return result;
		}

		SinopacOrderVO sinopacOrderVO = result.getData();
		if (!sinopacOrderVO.isSuccess()) {
			return Result.createFail(sinopacOrderVO.getResponseMsg());
		}

		if (sinopacOrderVO.isSettlementProcessSuccess()) {
			return sinopacCreditCardConfig.refund(dto);
		}

		if (sinopacOrderVO.isSettlementProcessPending()) {
			Result cancelCreditCardPayment = sinopacCreditCardConfig.cancelCreditCardPayment(dto);
			if (cancelCreditCardPayment.isSuccess()) {
				return sinopacCreditCardConfig.cancelCreditCardAuth(dto);
			}
		}

		return sinopacCreditCardConfig.cancelCreditCardAuth(dto);
	}

	@Override
	public Result<SinopacOrderVO> queryOrder(CreditCardAuthDTO dto) {
		return sinopacCreditCardConfig.queryOrder(dto);
	}

	@Override
	public Result<CreditCardCallbackVO> callback(Map<String, String> params) {
		String callbackMessage = JSONObject.toJSONString(params);
		String orderNo;
		if (params.containsKey("approveCode")) {
			orderNo = params.get("oid");
		} else {
			orderNo = params.get("OrderNumber");
		}
		if (!isProduction()) {
			return getOrderStatusMock(params);
		}
		return getOrderStatus(callbackMessage, orderNo);
	}

	private boolean isProduction() {
		String prod = AppConstant.PROD_CODE;
		List<String> list = new ArrayList<>(Arrays.asList(environment.getActiveProfiles()));
		return list.contains(prod);
	}

	public Result<CreditCardCallbackVO> getOrderStatusMock(Map<String, String> params) {
		String callbackMessage = JSONObject.toJSONString(params);
		String orderNo = params.get("oid");
		String pan = params.get("pan");
		String approveCode = params.get("approveCode");
		String transAmt = params.get("transAmt");
		String responseCode = params.get("responseCode");
		String responseMsg = params.get("responseMsg");
		String transDate = params.get("transDate");
		String transTime = params.get("transTime");
		if (ArrayUtils.contains(TIME_OUT, responseCode)) {
			return Result.data(501, new CreditCardCallbackVO().setOrderNo(orderNo), responseMsg);
		}
		if (!responseCode.equalsIgnoreCase("00")) {
			return Result.data(502, new CreditCardCallbackVO().setOrderNo(orderNo), responseMsg);
		}
		String transDateTime = transDate + transTime;
		LocalDateTime payTime = LocalDateTime.parse(transDateTime, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		return Result.data(new CreditCardCallbackVO()
			.setAmount(new BigDecimal(transAmt))
			.setCallbackMessage(callbackMessage)
			.setAuthCode(approveCode)
			.setPayTime(DateUtils.formatDateTime(payTime))
			.setCardNumber(Func.toStr(pan, ""))
			.setTransactionId(orderNo).setOrderNo(orderNo));
	}

	private Result<CreditCardCallbackVO> getOrderStatus(String callbackMessage, String orderNo) {
		Result<SinopacOrderVO> result = sinopacCreditCardConfig.queryOrder(new CreditCardAuthDTO().setTransactionId(orderNo));
		if (!result.isSuccess()) {
			log.error("訂單號：{}異常, 查詢信用卡銀行訂單結果===={}", orderNo, result.getMsg());
			return Result.fail(result.getMsg());
		}
		SinopacOrderVO sinopacOrderVO = result.getData();
		log.info("訂單號：{}, 查詢信用卡銀行訂單結果===={}", orderNo, Func.toJson(sinopacOrderVO));
		String code = sinopacOrderVO.getResponseCode();
		if (ArrayUtils.contains(TIME_OUT, code)) {
			return Result.data(501, new CreditCardCallbackVO().setOrderNo(orderNo), sinopacOrderVO.getResponseMsg());
		}
		if (!sinopacOrderVO.isSuccess()) {
			return Result.data(502, new CreditCardCallbackVO().setOrderNo(orderNo), sinopacOrderVO.getResponseMsg());
		}
		if (Func.isBlank(callbackMessage)) {
			callbackMessage = Func.toJson(sinopacOrderVO);
		}
		String transAmt = sinopacOrderVO.getTransAmt();
		String approveCode = sinopacOrderVO.getApproveCode();
		String pan = Func.toStr(sinopacOrderVO.getPan(), "");
		String transDateTime = sinopacOrderVO.getTransDate() + sinopacOrderVO.getTransTime();
		LocalDateTime payTime = LocalDateTime.parse(transDateTime, DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
		return Result.data(new CreditCardCallbackVO()
			.setAmount(new BigDecimal(transAmt))
			.setCallbackMessage(callbackMessage).setPayTime(DateUtils.formatDateTime(payTime))
			.setAuthCode(approveCode).setCardNumber(pan)
			.setTransactionId(orderNo).setOrderNo(orderNo));
	}

	@Override
	public Result<CreditCardCallbackVO> activeRequestStatus(String orderNo) {
		return getOrderStatus("", orderNo);
	}

	@Override
	public Result creditCardAuthMock(CreditCardAuthDTO cardAuthDTO) {
		cardAuthDTO.setUserIp(WebUtil.getIP());
		return sinopacCreditCardConfig.generateCreditCardPaymentMock(cardAuthDTO);
	}
}
