package org.springblade.user.utils;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserAlert;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;

@Service
public class MessageFactory {

    public ImMessage alertMessage(UserAlert alert, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setDestId(alert.getUserId());
        msg.setFromId(alert.getUserId());
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent(alert.getContent());
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MESSAGE_TIP_NOTICE);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	public ImMessage otherLoginNotice(long fromId, String content, int device) {
		ImMessage msg = new ImMessage();
		msg.setDestId(fromId);
		msg.setFromId(fromId);
		msg.setContent(content);
		msg.setDevType(device);
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_OTHER_LOGIN);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 实名认证通知
	 */
	public ImMessage realAuthNotice(ImUser robot, Long destId, Integer status, String failureReason, Integer messageType) {
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(robot.getId());
		msg.setFromName(robot.getNickName());
		msg.setImageIconUrl(robot.getHeadUrl());
		msg.setContent("{\"status\":" + status + ",\"failureReason\":\"" + failureReason + "\"}");
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(messageType);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 修改了资料通知好友
	 *
	 * @param fromId 修改资料的人
	 * @param destId 好友
	 */
	public ImMessage userModifyProfileNotice(long fromId, long destId, ImUser user) {
		HashMap<String, Object> imUser = new HashMap<>();
		imUser.put("nickName", user.getNickName());
		imUser.put("district", StringUtils.isBlank(user.getDistrict()) ? "" : user.getDistrict());
		imUser.put("city", StringUtils.isBlank(user.getCity()) ? "" : user.getCity());
		imUser.put("province", StringUtils.isBlank(user.getProvince()) ? "" : user.getProvince());
		imUser.put("name", StringUtils.isBlank(user.getNickName()) ? "" : user.getNickName());
		imUser.put("sex", StringUtils.isBlank(user.getSex()) ? "" : user.getSex());
		imUser.put("sign", StringUtils.isBlank(user.getSign()) ? "" : user.getSign());
		imUser.put("headUrl", StringUtils.isBlank(user.getHeadUrl()) ? "" : user.getHeadUrl());
		imUser.put("id", user.getId());
		imUser.put("feedBackImage", user.getFeedBackImage());
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(fromId);
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(JSON.toJSONString(imUser));
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_MODIFY_PROFILE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * TalkMoney活动奖励
	 */
	public ImMessage talkMoneyAwardNotice(ImUser user, Integer type, BigDecimal amt) {
		ImMessage msg = new ImMessage();
		msg.setDestId(user.getId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent("{\"amt\":" + MoneyFormatUtils.toString(amt) + ",\"type\":\"" + type + "\"}");
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_TALK_MONEY_AWARD);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
