package org.springblade.activity.utils;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class MessageFactory {
	/**
	 * 購點滿贈通知
	 * @param user
	 * @param money  充值金額
	 * @param giftAmount  贈送金額
	 * @param giftType  贈送貨幣類型
	 * @return
	 */
	public ImMessage purchasePresentationNotice(ImUser user, BigDecimal money,BigDecimal giftAmount,Integer giftType){
		Kv content = Kv.create()
			.set("giftType",giftType)
			.set("money", MoneyFormatUtils.toString(money))
			.set("giftAmount", MoneyFormatUtils.toString(giftAmount));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_PRESENTATION_MONEY);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 宗教祈福消費通知
	 * @param user
	 * @param money
	 * @param payType
	 * @param orderNo
	 * @return
	 */
	public ImMessage religiousBlessingConsumerNotice(ImUser user, BigDecimal money, BigDecimal ptAmt, Integer payType, String orderNo){
		Kv content = Kv.create()
			.set("payType", payType)
			.set("money", MoneyFormatUtils.toString(money))
			.set("ptAmt", MoneyFormatUtils.toString(ptAmt))
			.set("orderNo", orderNo);
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_RELIGIOUS_BLESSING_CONSUMER);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 演唱會消費通知
	 * @param user
	 * @param money
	 * @param payType
	 * @param orderNo
	 * @return
	 */
	public ImMessage concertConsumerNotice(ImUser user, BigDecimal money, BigDecimal ptMoney, Integer payType, String orderNo){
		Kv content = Kv.create()
			.set("payType", payType)
			.set("orderNo", orderNo)
			.set("amt", MoneyFormatUtils.toString(money))
			.set("ptAmt", MoneyFormatUtils.toString(ptMoney));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_SCHOOL_CONCERT_CONSUMER);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 演唱會退款通知
	 * @param user
	 * @param activityName
	 * @param refundMoney
	 * @param orderNo
	 * @return
	 */
	public ImMessage concertRefundNotice(ImUser user, String activityName, BigDecimal refundMoney, String orderNo){
		Kv content = Kv.create()
			.set("activityName", activityName)
			.set("orderNo", orderNo)
			.set("refundMoney", MoneyFormatUtils.toString(refundMoney));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CONCERT_REFUND);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}


	/**
	 * 消費贈送通知
	 * @param user   用戶
	 * @param money  消費金額
	 * @param giftAmount  贈送金額
	 * @param presentationType  贈送類型  0：固定贈送  1：按消費比例贈送
	 * @param percentage  比例
	 * @return
	 */
	public ImMessage consumerPresentationNotice(ImUser user, BigDecimal money,BigDecimal giftAmount,BigDecimal percentage,Integer presentationType){
		Kv content = Kv.create()
			.set("money", MoneyFormatUtils.toString(money))
			.set("giftAmount", MoneyFormatUtils.toString(giftAmount))
			.set("percentage", percentage)
			.set("presentationType",presentationType);
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CONSUMER_PRESENTATION);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 註冊贈送通知
	 * @param user
	 * @param title  活動名
	 * @param giftAmount  贈送金額
	 * @param giftType  贈送貨幣類型
	 * @return
	 */
	public ImMessage registerActivityNotice(ImUser user, String title, BigDecimal giftAmount, Integer giftType){
		Kv content = Kv.create()
			.set("giftType",giftType)
			.set("title", title)
			.set("giftTime", DateUtil.formatDateTime(DateUtils.now()))
			.set("giftAmount", MoneyFormatUtils.toString(giftAmount));
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_REGISTER_ACTIVITY);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
