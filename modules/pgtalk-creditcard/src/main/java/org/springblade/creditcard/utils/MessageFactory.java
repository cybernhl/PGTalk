package org.springblade.creditcard.utils;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class MessageFactory {

	/**
	 * 信用卡消费通知
	 * @param userId 商家ID
	 * @param destId 用户id
	 * @param type 0 扫码支付 1 綁定信用卡
	 * @param businessId
	 * @param amt
	 * @return
	 */
	public ImMessage creditCardConsumerNotice(Long userId, Long destId, String businessName, String avatar, Integer type, String businessId, BigDecimal amt,BigDecimal disPtPrice) {
		JSONObject content = new JSONObject();
		content.put("amt", MoneyFormatUtils.toString(amt));
		content.put("type", type);
		content.put("businessId", businessId);
		content.put("disPtPrice",disPtPrice);
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(userId);
		msg.setFromName(businessName);
		msg.setImageIconUrl(avatar);
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CREDIT_CARD_CONSUMER);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 信用卡退款通知
	 * @param user 用户
	 * @param destId 對方ID
	 * @param type 0 綁定信用卡退款
	 * @param amt
	 * @return
	 */
	public ImMessage creditCardRefundNotice(ImUser user, Long destId, Integer type, BigDecimal amt) {
		JSONObject content = new JSONObject();
		content.put("amt", MoneyFormatUtils.toString(amt));
		content.put("type", type);
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_CREDIT_CARD_REFUND_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
