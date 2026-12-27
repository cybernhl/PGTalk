package org.springblade.creditcard.adapter;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springblade.im.activity.feign.IReligiousBlessingClient;
import org.springblade.im.activity.vo.ReligiousPayOrderVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 宗教祈福信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class ReligousBlessingCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IReligiousBlessingClient religiousBlessingClient;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;
	@Autowired
	private IFinanceClient financeClient;

	@Override
	public OrderType getOrderType() {
		return OrderType.Blessing;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		String orderNo = creditCardPayDTO.getOrderNo();
		ReligiousBlessingOrder religiousBlessingOrder = religiousBlessingClient.getReligiousBlessingOrder(loginUserId, orderNo).getData();
		if (Func.isEmpty(religiousBlessingOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.SUCCESS.getCode() == religiousBlessingOrder.getPayStatus()) {
			return Result.createFail("訂單已付款,请勿重复操作");
		}
		if (PayStatus.NO_PAY.getCode() != religiousBlessingOrder.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		UserCreditCard creditCard = getCreditCard.getData();
		BigDecimal money =  religiousBlessingOrder.getTotalPrice();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, religiousBlessingOrder.getBusinessId(), money, creditCardPayDTO.getUsePt(), getOrderType().getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		String remark = "祈福點燈";
		String transactionId = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(realMoney)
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
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, religiousBlessingOrder.getId(), loginUserId, religiousBlessingOrder.getBusinessId(), type,
				realMoney, orderType, remark, Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<ReligiousBlessingOrder> blessingOrder = religiousBlessingClient.getReligiousBlessingOrder(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId());
		if (!blessingOrder.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		ReligiousBlessingOrder religiousBlessingOrder = blessingOrder.getData();
		if (Func.isEmpty(religiousBlessingOrder.getId())) {
			return Result.createFail("訂單不存在");
		}
		if (PayStatus.SUCCESS.getCode() == religiousBlessingOrder.getPayStatus()) {
			return Result.createFail("訂單已付款,请勿重复操作");
		}
		if (PayStatus.NO_PAY.getCode() != religiousBlessingOrder.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}

		DiscountActivityPayBO discountActivityPayBO = JSON.parseObject(creditCardConsumerRecord.getExtendData(), DiscountActivityPayBO.class);
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();

		// 優惠券折扣
		religiousBlessingOrder.setCouponId(discountActivityPayBO.getCouponId());
		religiousBlessingOrder.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		religiousBlessingOrder.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		religiousBlessingOrder.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		religiousBlessingOrder.setDiscount(discountActivityPayBO.getDiscountMoney());
		religiousBlessingOrder.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		religiousBlessingOrder.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		religiousBlessingOrder.setUserPayAfterDiscount(userPayAfterDiscount);
		religiousBlessingOrder.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());
		// PT活动
		religiousBlessingOrder.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		religiousBlessingOrder.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		religiousBlessingOrder.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		// 實際支付金額
		religiousBlessingOrder.setMerchantRealMoney(merchantRealMoney);
		religiousBlessingOrder.setRealMoney(realMoney);
		religiousBlessingOrder.setUserId(creditCardConsumerRecord.getUserId());
		religiousBlessingOrder.setPayType(PayType.信用卡.getCode());
		religiousBlessingOrder.setUpdateTime(LocalDateTime.now());

		R<ReligiousPayOrderVO> creditCardPaySuccess = religiousBlessingClient.religiousBlessingPaySuccess(religiousBlessingOrder);
		if (!creditCardPaySuccess.isSuccess()) {
			throw new ServiceException(creditCardPaySuccess.getMsg());
		}
		LocalDateTime now = LocalDateTime.now();
		creditCardConsumerRecord.setPayStatus(PayStatus.SUCCESS.getCode());
		creditCardConsumerRecord.setUpdateTime(now);
		creditCardConsumerRecordService.updateById(creditCardConsumerRecord);

		// 保存授权记录
		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
		BeanUtil.copy(creditCardConsumerRecord, creditCardConsumerDetailRecord);
		creditCardConsumerDetailRecord.setCreateTime(now);
		creditCardConsumerDetailRecord.setUpdateTime(now);
		creditCardConsumerDetailRecord.setTradeType(1);
		creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
		creditCardConsumerDetailRecordService.save(creditCardConsumerDetailRecord);

		Map<String, Object> order = Maps.newHashMap();
		order.put("orderNo", creditCardConsumerRecord.getAssociateId());
		order.put("payment", MoneyFormatUtils.toString(religiousBlessingOrder.getTotalPrice()));
		order.put("payTime", DateUtils.formatDateTime(religiousBlessingOrder.getPayTime()));
		order.put("discountMoney", MoneyFormatUtils.toString(religiousBlessingOrder.getDiscount()));
		order.put("couponDiscountMoney",MoneyFormatUtils.toString(religiousBlessingOrder.getCouponDiscountMoney()));
		order.put("ptDiscountMoney", MoneyFormatUtils.toString(religiousBlessingOrder.getPtDiscountMoney()));
		order.put("realMoney", MoneyFormatUtils.toString(religiousBlessingOrder.getRealMoney()));
		order.put("lightUpInfo", Func.toJson(creditCardPaySuccess.getData()));

		return Result.data(order);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
		religiousBlessingClient.updateReligiousBlessingOrderStatus(orderNo, code);
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<ReligiousBlessingOrder> blessingOrder = religiousBlessingClient.getReligiousBlessingOrder(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId());
		if (!blessingOrder.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		ReligiousBlessingOrder religiousBlessingOrder = blessingOrder.getData();
		ReligiousBlessingConfig religiousBlessingConfig = religiousBlessingClient.getReligiousBlessingConfig(religiousBlessingOrder.getTempleId()).getData();
		Map<String, Object> order = Maps.newHashMap();
		order.put("orderNo", creditCardConsumerRecord.getAssociateId());
		order.put("payment", MoneyFormatUtils.toString(religiousBlessingOrder.getTotalPrice()));
		order.put("discountMoney", MoneyFormatUtils.toString(religiousBlessingOrder.getDiscount()));
		order.put("couponDiscountMoney",MoneyFormatUtils.toString(religiousBlessingOrder.getCouponDiscountMoney()));
		order.put("ptDiscountMoney", MoneyFormatUtils.toString(religiousBlessingOrder.getPtDiscountMoney()));
		order.put("realMoney", MoneyFormatUtils.toString(religiousBlessingOrder.getRealMoney()));
		order.put("payTime", DateUtils.formatDateTime(religiousBlessingOrder.getPayTime()));
		order.put("lightUpInfo", Func.toJson(new ReligiousPayOrderVO()
			.setOrderNo(religiousBlessingOrder.getId())
			.setTempleId(religiousBlessingConfig.getId())
			.setLightUpBackGroundImg(religiousBlessingConfig.getLightUpBackGroundImg())
			.setLightUpFinishImg(religiousBlessingConfig.getLightUpFinishImg())
			.setReminderDesc(religiousBlessingConfig.getReminderDesc())));
		return Result.data(order);
	}
}
