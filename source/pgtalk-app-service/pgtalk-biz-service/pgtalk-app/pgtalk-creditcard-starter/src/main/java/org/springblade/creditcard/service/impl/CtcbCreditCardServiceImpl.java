package org.springblade.creditcard.service.impl;

import com.hyweb.posapi_npg.Decrypt;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.enums.CreditCardType;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.props.CtbcCreditCardConfig;
import org.springblade.creditcard.service.CreditCardApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 16:18
 */
@Slf4j
@Primary
@Service
public class CtcbCreditCardServiceImpl implements CreditCardApiService {

    @Autowired
    private CtbcCreditCardConfig ctbcCreditCardConfig;

	@Override
	public CreditCardType getType() {
		return CreditCardType.ctcb;
	}

	public static final String CANCEL_STATUS = "10";

	public static final String CANCEL_CODE = "88";

	@Override
	public Result creditCardAuth(CreditCardAuthDTO cardAuthDTO) {
		return ctbcCreditCardConfig.generateCreditCardPaymentAddress(cardAuthDTO);
	}

	@Override
	public Result refund(CreditCardAuthDTO dto) {
		return Result.status(true);
	}

	@Override
	public Result queryOrder(CreditCardAuthDTO dto) {
		return Result.status(true);
	}

	@Override
	public Result<CreditCardCallbackVO> callback(Map<String, String> params) {
		String merID = params.get("merID");
		String URLResEnc = params.get("URLResEnc");
		Decrypt dec = new Decrypt();
		dec.Decryption(URLResEnc, ctbcCreditCardConfig.getSignKey());
		String orderNo = dec.getLidm();
		log.info("中信银行支付回调===={}", dec.getDec());
		if (!StringUtils.equals(merID, ctbcCreditCardConfig.getMerID())) {
			log.error("中信信用卡支付回调商户不匹配====={}", Func.toJson(params));
			return Result.data(500, new CreditCardCallbackVO().setOrderNo(orderNo), "付款失敗");
		}
		if (StringUtils.equals(CANCEL_STATUS, dec.getStatus()) && StringUtils.equals(CANCEL_CODE, dec.getErrcode())) {
			return Result.data(501, new CreditCardCallbackVO().setOrderNo(orderNo), "訂單已取消");
		}
		return Result.data(new CreditCardCallbackVO()
			.setAmount(new BigDecimal(dec.getAuthAmt()))
			.setAuthCode(dec.getAuthCode()).setCardNumber(dec.getCardNumber())
			.setTransactionId(dec.getXid()).setOrderNo(orderNo));
	}

	@Override
	public Result<CreditCardCallbackVO> activeRequestStatus(String orderNo) {
		return Result.fail("不提供此接口");
	}

	@Override
	public Result creditCardAuthMock(CreditCardAuthDTO cardAuthDTO) {
		return Result.fail("不提供此接口");
	}

}
