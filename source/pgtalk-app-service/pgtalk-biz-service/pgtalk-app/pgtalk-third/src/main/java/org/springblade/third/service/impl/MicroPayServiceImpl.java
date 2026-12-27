package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.ApiResult;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.vo.PgPayOrderVO;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.third.enums.TradeState;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserSetting;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.cache.PaymentCodeManager;
import org.springblade.third.model.vo.PayOrderCallbackVO;
import org.springblade.third.model.vo.PaymentCodeInfo;
import org.springblade.third.service.MicroPayService;
import org.springblade.third.service.UserPayOrdersService;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 付款碼支付
 *
 * @author Tyd
 * @date 2022-10-13 18:27
 */
@Slf4j
@Service
public class MicroPayServiceImpl implements MicroPayService {

	@Autowired
	private UserPayOrdersService userPayOrdersService;

	@Autowired
	private PaymentCodeManager paymentCodeManager;

	@Autowired
	private IAppUserClient appUserClient;

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private MessageFactory msgFactory;

	@Autowired
	private ProducerManger producerManger;


	@Override
	@GlobalTransactional
	public ApiResult microPay(UserPayOrders payOrders, MerchantManager merchantManager) {
		String passwordFreePaymentCap = Func.toStr(ParamCache.getValue(SysConfigEnum.付款碼免密支付上限.getCode()), "1000");
		BigDecimal paymentCap = new BigDecimal(passwordFreePaymentCap);
		BigDecimal total = payOrders.getTotal();
		Long userId = payOrders.getUserId();
		ImUser user = PGTalkUserCache.getImUser(userId);

		Integer autoUseDiscount = 1;
		R<UserSetting> userSetting = appUserClient.getUserSetting(userId);
		if (userSetting.isSuccess()) {
			autoUseDiscount = Optional.ofNullable(userSetting.getData()).map(UserSetting::getAutoUseDiscount).orElse(1);
		}

		BigDecimal useDiscountMoney = payOrders.getUseDiscountMoney();
		boolean enablePaymentCodePasswordFreePayment = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否啟用付款碼免密支付.getCode()), true);
		if (!enablePaymentCodePasswordFreePayment || (enablePaymentCodePasswordFreePayment && total.compareTo(paymentCap) >= 0)) {
			payOrders.setTradeState(TradeState.USER_PAYING.name());
			payOrders.setTradeStateDesc(TradeState.USER_PAYING.getMessage());
			userPayOrdersService.updateById(payOrders);

			PgPayOrderVO orderVO = new PgPayOrderVO();
			orderVO.setOutTradeNo(payOrders.getOutTradeNo());
			orderVO.setName(merchantManager.getName());
			orderVO.setDescription(payOrders.getDescription());
			orderVO.setTotal(MoneyFormatUtils.toString(payOrders.getTotal()));
			orderVO.setBusinessId(payOrders.getBusinessId());
			orderVO.setTradeType(payOrders.getTradeType());
			orderVO.setRedirectUrl(payOrders.getRedirectUrl());
			orderVO.setBusinessId(payOrders.getBusinessId());
			orderVO.setAppId(payOrders.getMchId());
			orderVO.setAutoUseDiscount(autoUseDiscount);
			orderVO.setUseDiscountMoney(useDiscountMoney);
			ImMessage msg = msgFactory.paymentCodePayNotice(user, orderVO);
			producerManger.sendForwardAndStoreMsg(msg, userId);
			return ApiResult.fail(PayStatusCodeEnum.USER_PAYING);
		}
		BigDecimal noDiscountMoney = total.subtract(useDiscountMoney);
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, payOrders.getBusinessId(), useDiscountMoney, autoUseDiscount, OrderType.PgPay.getCode(), "");
		if (!calculateDiscountDeduction.isSuccess()) {
			return ApiResult.fail(PayStatusCodeEnum.SYSTEMERROR);
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		if (noDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			discountActivityPayBO.setAmount(discountActivityPayBO.getAmount().add(noDiscountMoney));
			discountActivityPayBO.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount().add(noDiscountMoney));
			discountActivityPayBO.setUserPayAfterDiscount(discountActivityPayBO.getUserPayAfterDiscount().add(noDiscountMoney));
			discountActivityPayBO.setRealMoney(discountActivityPayBO.getRealMoney().add(noDiscountMoney));
			log.info("商家實際優惠金額===={}", Func.toJson(discountActivityPayBO));
		}
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) < 0) {
			return ApiResult.fail(PayStatusCodeEnum.SYSTEMERROR);
		}
		if (!financeClient.validateBalance(userId, realMoney).getData()) {
			payOrders.setTradeState(TradeState.PAY_ERROR.name());
			payOrders.setTradeStateDesc(PayStatusCodeEnum.NOT_ENOUGH.getMessage());
			userPayOrdersService.updateById(payOrders);
			paymentCodeManager.delUserPaymentCode(userId, payOrders.getPaymentCode());
			ImMessage successMsg = msgFactory.paymentCodeConsumeNotice(user, 0L, "", PayType.PGP.getCode(), BigDecimal.ZERO, BigDecimal.ZERO, LocalDateTime.now(), PayStatusCodeEnum.NOT_ENOUGH.name(), PayStatusCodeEnum.NOT_ENOUGH.getMessage());
			producerManger.sendForwardAndStoreMsg(successMsg, userId);
			return ApiResult.fail(PayStatusCodeEnum.NOT_ENOUGH);
		}
		userPayOrdersService.paySuccess(userId, payOrders, discountActivityPayBO, LocalDateTime.now());

		PayOrderCallbackVO payOrderCallbackVO = new PayOrderCallbackVO();
		BeanUtils.copyProperties(payOrders, payOrderCallbackVO);
		payOrderCallbackVO.setExpireTime(DateUtils.formatDateTime(payOrders.getExpireTime()));
		payOrderCallbackVO.setPayTime(DateUtils.formatDateTime(payOrders.getPayTime()));
		payOrderCallbackVO.setPayer(userId.toString());

		return ApiResult.data(payOrderCallbackVO);
	}

	@Override
	public PaymentCodeInfo generatePaymentCode(Long userId) {
		String userPaymentCode = IdWorker.getIdStr();
		int expirationTime = Func.toInt(ParamCache.getValue(SysConfigEnum.付款碼過期時間.getCode()), 2);
		Long userPaymentCodeExpired = TimeUnit.MINUTES.toSeconds(expirationTime);
		paymentCodeManager.saveUserPaymentCode(userId, userPaymentCode, userPaymentCodeExpired);
		Integer autoUseDiscount = 1;
		R<UserSetting> userSetting = appUserClient.getUserSetting(userId);
		if (userSetting.isSuccess()) {
			autoUseDiscount = Optional.ofNullable(userSetting.getData()).map(UserSetting::getAutoUseDiscount).orElse(1);
		}
		return new PaymentCodeInfo(userPaymentCode, autoUseDiscount, userPaymentCodeExpired);
	}


}
