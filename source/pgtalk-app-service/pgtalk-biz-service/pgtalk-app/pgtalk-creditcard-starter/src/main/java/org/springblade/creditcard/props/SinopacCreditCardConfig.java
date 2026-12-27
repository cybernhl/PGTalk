package org.springblade.creditcard.props;

import com.dxc.epos.api.ApiClient;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RandomType;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.SinopacOrderVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 17:04
 */
@Slf4j
@RefreshScope
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "creditcard.sinopac")
public class SinopacCreditCardConfig {

    private String requestUrl;

    private String merchantID;

    private String terminalID;

    private String securityId;

    private String frontendUrl;

	public String getCallbackUrl(String type, Integer appType) {
		String frontendUrl = this.frontendUrl.concat(StringPool.QUESTION_MARK).concat("appType=" + appType);
		return String.format(frontendUrl, type);
	}

	/**
	 * 生成信用卡支付信息
	 * @param dto
	 * @return
	 * @throws Exception
	 */
    @SneakyThrows
	public Result generateCreditCardPaymentAddress(CreditCardAuthDTO dto) {
		String cardNo = dto.getCardNo();
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid(this.merchantID);
		apiClient.setTid(this.terminalID);
		apiClient.setOid(dto.getTransactionId());
		apiClient.setTransCode("00");
		apiClient.setExpireDate(dto.getExpireDate());
		apiClient.setPan(cardNo);
		apiClient.setMemberId("");
		apiClient.setCvv2(dto.getSecurityCode());
		apiClient.setTransMode("0");
		apiClient.setTransAmt(MoneyFormatUtils.toString(dto.getAmount()));
		apiClient.setCustomerIp(dto.getUserIp());
		apiClient.setDoname(this.requestUrl);
		apiClient.setSecurityId(this.securityId);
		String callbackUrl = getCallbackUrl(OrderType.acquireByCode(dto.getOrderType()).name(), dto.getAppType());
		apiClient.setFrontendUrl(callbackUrl);
		apiClient.setDebug(true);
		int rtnCode;
		if (cardNo.startsWith("62")) {
			rtnCode = apiClient.postCup();
			log.info("银行卡:{},为银联卡执行银联授权==={}", cardNo, rtnCode);
		} else {
			rtnCode = apiClient.post();
			log.info("银行卡:{},为JVM执行JVM授权==={}", cardNo, rtnCode);
		}
		if (rtnCode == 1) {
			Map<String, String> result = Maps.newHashMap();
			result.put("jumpType", "1");
			result.put("content", apiClient.getHtml());
			return Result.data(result);
		}
		if (rtnCode == 2) {
			String responseCode = apiClient.getResponseCode();
			Map<String, String> params = Maps.newHashMap();
			params.put("approveCode", apiClient.getApproveCode());
			params.put("mid", apiClient.getMid());
			params.put("tid", apiClient.getTid());
			params.put("pan", apiClient.getPan());
			params.put("oid", apiClient.getOid());
			params.put("secureStatus", apiClient.getSecureStatus());
			params.put("transCode", apiClient.getTransCode());
			params.put("transMode", apiClient.getTransMode());
			params.put("transDate", apiClient.getTransDate());
			params.put("transTime", apiClient.getTransTime());
			params.put("transAmt", apiClient.getTransAmt());
			params.put("responseCode", responseCode);
			params.put("responseMsg", apiClient.getResponseMsg());

			if (apiClient.getResponseCode().equals("00")) {
				String resultUrl = callbackUrl + StringPool.AMPERSAND + createCallbackUrl(params);
				Map<String, String> result = Maps.newHashMap();
				result.put("jumpType", "2");
				result.put("content", resultUrl);
				return Result.data(result);
			}
		}
		return Result.createFail(apiClient.getResponseMsg());
    }

	@SneakyThrows
	public String createCallbackUrl(Map<String, String> params) {
		List<String> keys = new ArrayList<String>(params.keySet());
		Collections.sort(keys);
		String preStr = "";
		for (int i = 0; i < keys.size(); i++) {
			String key = keys.get(i);
			String value = Func.toStr(params.get(key));
			if (Func.isBlank(value)) {
				continue;
			}
			value = URLEncoder.encode(value, "UTF-8");
			if (i == keys.size() - 1) {
				preStr = preStr + key + StringPool.EQUALS + value;
			} else {
				preStr = preStr + key + StringPool.EQUALS + value + StringPool.AMPERSAND;
			}
		}
		return preStr;
	}

	/**
	 * 请款
	 * @param dto
	 * @return
	 * @throws Exception
	 */
	@SneakyThrows
	public Result creditCardPayment(CreditCardAuthDTO dto) {
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid(this.merchantID);
		apiClient.setTid(this.terminalID);
		apiClient.setOid(dto.getTransactionId());
		apiClient.setTransCode("02");
		apiClient.setApproveCode(dto.getApproveCode());
		apiClient.setTransAmt(MoneyFormatUtils.toString(dto.getAmount()));
		apiClient.setDoname(this.requestUrl);
		apiClient.setSecurityId(this.securityId);
		apiClient.setDebug(true);
		int rtnCode = apiClient.post();
		if (rtnCode == 2) {
			if (apiClient.getResponseCode().equals("00")) {
				return Result.createSimpleSuccess(apiClient.getResponseMsg());
			}
		}
		return Result.createFail(apiClient.getResponseMsg());
	}

	/**
	 * 取消请款
	 * @param dto
	 * @return
	 * @throws Exception
	 */
	@SneakyThrows
	public Result cancelCreditCardPayment(CreditCardAuthDTO dto) {
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid(this.merchantID);
		apiClient.setTid(this.terminalID);
		apiClient.setOid(dto.getTransactionId());
		apiClient.setTransCode("05");
		apiClient.setApproveCode(dto.getApproveCode());
		apiClient.setDoname(this.requestUrl);
		apiClient.setSecurityId(this.securityId);
		apiClient.setDebug(true);
		int rtnCode = apiClient.post();
		if (rtnCode == 2) {
			if (apiClient.getResponseCode().equals("00")) {
				return Result.createSimpleSuccess(apiClient.getResponseMsg());
			}
		}
		return Result.createFail(apiClient.getResponseMsg());
	}

	/**
	 * 查询订单
	 * @param dto
	 * @return
	 * @throws Exception
	 */
	@SneakyThrows
	public Result<SinopacOrderVO> queryOrder(CreditCardAuthDTO dto) {
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid(this.merchantID);
		apiClient.setOid(dto.getTransactionId());
		apiClient.setDoname(this.requestUrl);
		apiClient.setSecurityId(this.securityId);
		apiClient.setDebug(true);
		int rtnCode = apiClient.query();
		if (rtnCode == 2) {
			SinopacOrderVO sinopacOrderVO = new SinopacOrderVO()
				.setApproveCode(apiClient.getApproveCode())
				.setResponseCode(apiClient.getResponseCode())
				.setResponseMsg(apiClient.getResponseMsg())
				.setTransTime(apiClient.getTransTime())
				.setTransDate(apiClient.getTransDate())
				.setTransCode(apiClient.getTransCode())
				.setExecute(apiClient.getExecute())
				.setTransAmt(apiClient.getTransAmt())
				.setOid(apiClient.getOid())
				.setPan(apiClient.getPan());
			return Result.data(sinopacOrderVO);
		}
		return Result.fail(apiClient.getResponseMsg());
	}

	/**
	 * 退款
	 * @param dto
	 * @return
	 * @throws Exception
	 */
	@SneakyThrows
	public Result refund(CreditCardAuthDTO dto) {
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid(this.merchantID);
		apiClient.setTid(this.terminalID);
		apiClient.setOid(dto.getTransactionId());
		apiClient.setTransCode("03");
		apiClient.setApproveCode(dto.getApproveCode());
		apiClient.setTransAmt(MoneyFormatUtils.toString(dto.getAmount()));
		apiClient.setDoname(this.requestUrl);
		apiClient.setSecurityId(this.securityId);
		apiClient.setDebug(true);
		int rtnCode = apiClient.post();
		if (rtnCode == 2) {
			if (apiClient.getResponseCode().equals("00")) {
				return Result.data(apiClient.getTransCode());
			}
		}
		return Result.createFail(apiClient.getResponseMsg());
	}

	/**
	 * 取消授權
	 * @param dto
	 * @return
	 * @throws Exception
	 */
	@SneakyThrows
	public Result cancelCreditCardAuth(CreditCardAuthDTO dto) {
		ApiClient apiClient = new ApiClient();
		apiClient.clear();
		apiClient.setMid(this.merchantID);
		apiClient.setTid(this.terminalID);
		apiClient.setOid(dto.getTransactionId());
		apiClient.setTransCode("01");
		apiClient.setDoname(this.requestUrl);
		apiClient.setSecurityId(this.securityId);
		apiClient.setDebug(true);
		int rtnCode = apiClient.post();
		if (rtnCode == 2) {
			if (apiClient.getResponseCode().equals("00")) {
				return Result.data(apiClient.getTransCode());
			}
		}
		return Result.createFail(apiClient.getResponseMsg());
	}

	public Result generateCreditCardPaymentMock(CreditCardAuthDTO dto) {
		Map<String, String> params = Maps.newHashMap();
		String approveCode = Func.random(6, RandomType.INT);
		params.put("approveCode", approveCode);
		params.put("mid", this.merchantID);
		params.put("tid", this.terminalID);
		params.put("pan", dto.getCardNo());
		params.put("oid", dto.getTransactionId());
		params.put("secureStatus", "Y");
		params.put("transCode", "00");
		params.put("transMode", "0");
		params.put("transDate", DateUtils.format(LocalDate.now(), "yyyyMMdd"));
		params.put("transTime", DateUtils.format(LocalTime.now(), "HHmmss"));
		params.put("transAmt", MoneyFormatUtils.toString(dto.getAmount()));
		params.put("responseCode", "00");
		params.put("responseMsg", "成功交易" + approveCode);
		String callbackUrl = getCallbackUrl(OrderType.acquireByCode(dto.getOrderType()).name(), dto.getAppType());
		String resultUrl = callbackUrl + StringPool.AMPERSAND + createCallbackUrl(params);
		Map<String, String> result = Maps.newHashMap();
		result.put("jumpType", "2");
		result.put("content", resultUrl);
		return Result.data(result);
	}
}
