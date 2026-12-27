package org.springblade.creditcard.adapter;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.ITransReturnClient;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 扫码支付信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Service
public class QrCodeCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ITransReturnClient transferClient;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;

	@Override
	public OrderType getOrderType() {
		return OrderType.QRCode;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(user.getId(), creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		UserCreditCard creditCard = getCreditCard.getData();
		BigDecimal money =  MoneyFormatUtils.moneyFormatToBigDecimal(creditCardPayDTO.getAmount(), MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		Business business = PGTalkUserCache.getBusiness(creditCardPayDTO.getBusinessId());
		if (Func.isEmpty(business)) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		int orderType = getOrderType().getCode();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(user.getId(), creditCardPayDTO.getBusinessId(), money, creditCardPayDTO.getUsePt(), orderType, creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		// 用户实际支付金额
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		String transactionId = IdWorker.getIdStr();
		String remark = "掃碼支付";
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setAmount(realMoney)
			.setOrderType(orderType)
			.setRemark(remark)
			.setAppType(creditCardPayDTO.getAppType())
			.setCardNo(creditCard.getCardNo())
			.setExpireDate(creditCard.getYear() + creditCard.getMonth())
			.setSecurityCode(creditCard.getSecurityCode());
		Result result;
		if (!isEnableCreditCardPayMock()) {
			result = creditCardFactory.getCreditCardService(type).creditCardAuth(creditCardAuthDTO);
		} else {
			result = creditCardFactory.getCreditCardService(type).creditCardAuthMock(creditCardAuthDTO);
		}
		if (result.isSuccess()) {
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, null, user.getId(), creditCardPayDTO.getBusinessId(), type, realMoney, orderType, remark, Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		LocalDateTime now = LocalDateTime.now();
		Long userId = creditCardConsumerRecord.getUserId();
		Long destId = creditCardConsumerRecord.getDestId();
		String extendData = creditCardConsumerRecord.getExtendData();
		DiscountActivityPayBO qrCodePayBO = JSON.parseObject(extendData, DiscountActivityPayBO.class);

		R<Long> qrCodeCreditCardPaySuccess = transferClient.qrCodeCreditCardPaySuccess(userId, destId, extendData, creditCardConsumerRecord.getId());
		if (!qrCodeCreditCardPaySuccess.isSuccess()) {
			throw new ServiceException(qrCodeCreditCardPaySuccess.getMsg());
		}

		creditCardConsumerRecord.setAssociateId(qrCodeCreditCardPaySuccess.getData().toString());
		creditCardConsumerRecord.setPayStatus(PayStatus.SUCCESS.getCode());
		creditCardConsumerRecord.setUpdateTime(now);
		creditCardConsumerRecordService.updateById(creditCardConsumerRecord);

		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
		BeanUtil.copy(creditCardConsumerRecord, creditCardConsumerDetailRecord);
		creditCardConsumerDetailRecord.setCreateTime(now);
		creditCardConsumerDetailRecord.setUpdateTime(now);
		creditCardConsumerDetailRecord.setTradeType(1);
		creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
		creditCardConsumerDetailRecordService.save(creditCardConsumerDetailRecord);
		return Result.data(getQrcodeResult(now, destId, qrCodePayBO));
	}

	private Map<String, Object> getQrcodeResult(LocalDateTime now, Long destId, DiscountActivityPayBO qrCodePayBO) {
		// 通知收款人，已到账
		String name, businessId, avatar;
		ImUser destUser = PGTalkUserCache.getImUser(destId);
		Business business = PGTalkUserCache.getBusiness(destId);
		if (Func.isNotEmpty(business)) {
			name = business.getNickName();
			businessId = business.getId().toString();
			avatar = business.getAvatar();
		} else {
			name = destUser.getNickName();
			businessId = destId.toString();
			avatar = destUser.getHeadUrl();
		}
		Map<String, Object> order = Maps.newHashMap();
		order.put("payment", MoneyFormatUtils.toString(qrCodePayBO.getAmount()));
		order.put("discountMoney", MoneyFormatUtils.toString(qrCodePayBO.getDiscountMoney()));
		order.put("ptDiscountMoney", MoneyFormatUtils.toString(qrCodePayBO.getPtDiscountMoney()));
		order.put("couponDiscountMoney", MoneyFormatUtils.toString(qrCodePayBO.getCouponDiscountMoney()));
		order.put("realMoney", MoneyFormatUtils.toString(qrCodePayBO.getRealMoney()));
		order.put("payTime", DateUtils.localDateTime2Date(now));
		order.put("userId", businessId);
		order.put("avatar", avatar);
		order.put("nickName", name);
		return order;
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {

	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		if (PayStatus.SUCCESS.getCode() == creditCardConsumerRecord.getPayStatus()) {
			return Result.data(getQrcodeResult(creditCardConsumerRecord.getPayTime(), creditCardConsumerRecord.getDestId(), JSON.parseObject(creditCardConsumerRecord.getExtendData(), DiscountActivityPayBO.class)));
		} else {
			return Result.data(502, creditCardConsumerRecord.getOrderNo(), creditCardConsumerRecord.getPayStatusDesc());
		}
	}
}
