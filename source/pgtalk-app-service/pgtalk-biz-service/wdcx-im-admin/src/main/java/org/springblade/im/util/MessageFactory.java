package org.springblade.im.util;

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
	 * 宗教祈福點燈通知
	 * @param user
	 * @param recordId 祈福記錄ID
	 * @param orderNo 訂單號
	 * @param blessContent 祝福內容
	 * @param blessingName 祈福人
	 * @param lightUpImg 燈位圖
	 * @param thankImg 感謝圖
	 * @return
	 */
	public ImMessage religiousBlessingLightUpNotice(ImUser user,Long recordId, Long templeId, String lightName, String orderNo, String blessContent, String blessingName, String lightUpImg, String thankImg){
		Kv content = Kv.create()
			.set("lightName", lightName)
			.set("blessingName", blessingName)
			.set("lightUpImg", lightUpImg)
			.set("thankImg", thankImg)
			.set("blessContent", blessContent)
			.set("recordId", recordId)
			.set("templeId", templeId)
			.set("orderNo", orderNo);
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_RELIGIOUS_BLESSING_LIGHT_UP);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 演唱會身心障礙優惠票審核通知
	 */
	public ImMessage concertTicketReviewNotice(ImUser user, Integer auditStatus, String auditRemark, String auditTime){
		Kv content = Kv.create()
			.set("auditStatus",auditStatus)
			.set("auditRemark",auditRemark)
			.set("auditTime",auditTime);
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_TICKET_REVIEW);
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
