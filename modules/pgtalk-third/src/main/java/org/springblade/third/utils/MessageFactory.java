package org.springblade.third.utils;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.vo.PgPayOrderVO;
import org.springblade.im.third.enums.LaLaMoveOrderStatus;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Service
public class MessageFactory {

	/**
	 * 消费通知
	 * @param user
	 * @param type 0 大車隊 1 CQ理髮充值
	 * @param amt
	 * @return
	 */
	public ImMessage consumeNotice(ImUser user, Integer type, BigDecimal amt) {
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent("{\"amt\":" + MoneyFormatUtils.toString(amt) + ",\"type\":\"" + type + "\"}");
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CONSUME_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 充值到账通知
	 *
	 * @param
	 * @param fromId
	 */
	public ImMessage rechargeNotice(long fromId, String type, BigDecimal amt, ImUser user) {
		ImMessage msg = new ImMessage();
		msg.setDestId(fromId);
		msg.setFromId(fromId);
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent("{\"amt\":" + MoneyFormatUtils.toString(amt) + ",\"type\":\"" + type + "\"}");
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_RECHARGE_MONEY);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}


	/**
	 * 外送服务消费通知
	 * @param user
	 * @param orderId 外送訂單ID
	 * @param transactionId 訂單號
	 * @param orderType 0 外送服務 1 外送服務優先費
	 * @param payType 0 PGP 1 信用卡
	 * @param amt 實際支付金額
	 * @param ptAmt pt抵扣
	 * @return
	 */
	public ImMessage deliveryConsumeNotice(ImUser user, String orderId, String transactionId, Integer orderType, Integer payType, BigDecimal amt, BigDecimal ptAmt) {
		Kv content = Kv.create()
			.set("payType", payType)
			.set("orderId", orderId)
			.set("transactionId", transactionId)
			.set("orderType", orderType)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_DELIVERY_CONSUMER);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * LaLaMove订单状态通知
	 * @param user
	 * @param orderStatus 状态
	 * @param carModel 车型
	 * @param orderId 外送訂單ID
	 * @param transactionId 訂單號
	 * @return
	 */
	public ImMessage laLaMoveOrderStatusNotice(ImUser user, LaLaMoveOrderStatus orderStatus, String orderId, String transactionId, String carModel) {
		Kv content = Kv.create()
			.set("status", orderStatus.name())
			.set("carModel", carModel)
			.set("orderId", orderId)
			.set("transactionId", transactionId);
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_DELIVERY_STATUS);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 叫車服務狀態變更通知
	 * @param user
	 * @param traState
	 * @param orderId
	 * @return
	 */
	public ImMessage callTaxiOrderStatusNotice(ImUser user, Integer traState, String orderId) {
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(Kv.create().set("status", traState).set("orderId", orderId)));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CALL_TAXI_STATUS);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * PG支付消費
	 * @param user
	 * @param amt
	 * @param payType
	 * @param ptAmt
	 * @return
	 */
	public ImMessage thirdConsumeNotice(ImUser user, Long businessId, String businessName, Integer payType, BigDecimal amt, BigDecimal ptAmt, LocalDateTime payTime) {
		Kv content = Kv.create()
			.set("businessId", businessId)
			.set("businessName", businessName)
			.set("payType", payType)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt))
			.set("payTime", DateUtils.formatDateTime(payTime))
			;
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(user.getId());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_PG_PAY_CONSUME_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 付款碼支付通知
	 * @param user
	 * @param payOrderVO
	 * @return
	 */
	public ImMessage paymentCodePayNotice(ImUser user, PgPayOrderVO payOrderVO) {
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(user.getId());
		msg.setContent(Func.toJson(payOrderVO));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_PAYMENT_CODE_PAY_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 付款碼消費
	 * @param user
	 * @param amt
	 * @param payType
	 * @param ptAmt
	 * @return
	 */
	public ImMessage paymentCodeConsumeNotice(ImUser user, Long businessId, String businessName, Integer payType, BigDecimal amt, BigDecimal ptAmt, LocalDateTime payTime, String payStatus, String payStatusDesc) {
		Kv content = Kv.create()
			.set("businessId", businessId)
			.set("businessName", businessName)
			.set("payStatus", payStatus)
			.set("payStatusDesc", payStatusDesc)
			.set("payType", payType)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt))
			.set("payTime", DateUtils.formatDateTime(payTime))
			;
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(user.getId());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_PAYMENT_CODE_CONSUME_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 儲值碼儲值成功
	 * @param user
	 * @return
	 */
	public ImMessage rechargeSuccessNotice(ImUser user, Long businessId, String businessName, BigDecimal amt, LocalDateTime rechargeTime) {
		Kv content = Kv.create()
			.set("businessId", businessId)
			.set("businessName", businessName)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("rechargeTime", DateUtils.formatDateTime(rechargeTime))
			;
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(user.getId());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_RECHARGE_CODE_SUCCESS_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 刷新頁面
	 * @param user
	 * @return
	 */
	public ImMessage refreshQrCodeNotice(ImUser user, String page) {
		Kv content = Kv.create()
			.set("refreshPage", page);
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(user.getId());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_REFRESH_PAGE_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * pg支付消費退款
	 * @param user
	 * @param amt
	 * @param ptAmt
	 * @return
	 */
	public ImMessage pgPayConsumeRefundNotice(ImUser user, String businessName, BigDecimal amt, BigDecimal ptAmt, Date refundTime) {
		Kv content = Kv.create()
			.set("businessName", businessName)
			.set("amt", MoneyFormatUtils.toString(amt))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt))
			.set("refundTime", DateUtils.formatDateTime(refundTime));
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(user.getId());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_PG_PAY_CONSUME_REFUND_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
