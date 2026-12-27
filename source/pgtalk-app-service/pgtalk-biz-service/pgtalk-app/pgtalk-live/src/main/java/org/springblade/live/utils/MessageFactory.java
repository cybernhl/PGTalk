package org.springblade.live.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.VoiceTextDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;

@Service
public class MessageFactory {

	/**
	 * 声聊音频
	 * @param voiceChatUser 声聊主播
	 * @param userId 接受者
	 * @param audioUrl 影片地址
	 * @return
	 */
	public ImMessage voiceChatAudioMessage (ImUser voiceChatUser,Long userId,String audioUrl,String audioTime,Long sendTime) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("audioUrl",audioUrl);
		jsonObject.put("audioTime",audioTime);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_AUDIO);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(sendTime);
		return msg;
	}

	/**
	 * 声聊视频
	 * @param voiceChatUser
	 * @param userId
	 * @param videoUrl
	 * @return
	 */
	public ImMessage voiceChatVideoMessage (ImUser voiceChatUser,Long userId,String videoUrl,String videoCover,String videoTime, Long sendTime) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("videoUrl",videoUrl);
		jsonObject.put("videoCover",videoCover);
		jsonObject.put("videoTime",videoTime);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_VIDEO);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(sendTime);
		return msg;
	}

	/**
	 * 声聊项目介绍
	 * @param voiceChatUser
	 * @param userId
	 * @param description
	 * @return
	 */
	public ImMessage voiceChatDescriptionMessage (ImUser voiceChatUser,Long userId,String description, Long sendTime) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("msgString",description);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_DESCRIPTION);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(sendTime);
		return msg;
	}

	/**
	 * 声聊欢迎语
	 * @param voiceChatUser
	 * @param userId
	 * @param welcome
	 * @return
	 */
	public ImMessage voiceChatWelcomeMessage (ImUser voiceChatUser,Long userId,String welcome, Long sendTime) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject = new JSONObject();
		jsonObject.put("msgString",welcome);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_WELCOME);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(sendTime);
		return msg;
	}

	/**
	 * 声聊结束语
	 * @param voiceChatUser
	 * @param userId
	 * @param finish
	 * @return
	 */
	public ImMessage voiceChatFinishMessage (ImUser voiceChatUser,Long userId,String finish) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject  = new JSONObject();
		jsonObject.put("msgString",finish);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_FINISH);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 声聊消费提醒
	 * @return
	 */
	public ImMessage voiceChatConsumeMessage (ImUser voiceChatUser,String consumeMessage,String orderNumber,Long userId) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject  = new JSONObject();
		jsonObject.put("msgString",consumeMessage);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_CONSUME);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		msg.setExtra(JSON.toJSONString(new HashMap<String,String>(){{
			put("orderNumber",orderNumber);
		}}));
		return msg;
	}

	/**
	 * 声聊个人介绍
	 */
	public ImMessage voiceChatIntroductionMessage (ImUser voiceChatUser,Long userId,String introduction,Long sendTime) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(userId);
		msg.setFromId(voiceChatUser.getId());
		msg.setFromName(voiceChatUser.getNickName());
		msg.setImageIconUrl(voiceChatUser.getHeadUrl());
		JSONObject jsonObject  = new JSONObject();
		jsonObject.put("msgString",introduction);
		msg.setContent(jsonObject.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_INTRODUCTION);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(sendTime);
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
	 * 关注主播开播通知
	 */
	public ImMessage liveOpenRoomNotice(ImUser user, Long destId, Long recordId) {
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		JSONObject content = new JSONObject();
		content.put("noticeContent", "Hello~我在開播唷！、快來看看吧～");
		content.put("openLiveTime", System.currentTimeMillis());
		content.put("anchorId", user.getId());
		content.put("anchorName", user.getName());
		content.put("recordId", recordId);
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_LIVE_OPEN_ROOM);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}


	/**
	 * 主播审核
	 */
	public ImMessage liveNotice(ImUser robot, Long destId, Integer status, String failureReason, Integer messageType) {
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
	 * 声聊收款通知
	 */
	public ImMessage voiceReceiveNotice(Long fromId, String fromName,String avatar, Long destId,BigDecimal amt,Integer type,String orderNumber) {
		ImMessage msg = new ImMessage();
		msg.setFromId(fromId);
		msg.setFromName(fromName);
		msg.setImageIconUrl(avatar);
		msg.setDestId(destId);
		JSONObject content = new JSONObject();
		content.put("amt", MoneyFormatUtils.toString(amt));
		content.put("type",type);
		content.put("orderNumber", orderNumber);
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_RECEIVE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 声聊付款通知
	 */
	public ImMessage voicePaymentNotice(Long fromId, String fromName,String avatar, Long destId, BigDecimal amt,Integer type,String orderNumber) {
		ImMessage msg = new ImMessage();
		msg.setFromId(fromId);
		msg.setFromName(fromName);
		msg.setImageIconUrl(avatar);
		msg.setDestId(destId);
		JSONObject content = new JSONObject();
		content.put("amt", MoneyFormatUtils.toString(amt));
		content.put("type",type);
		content.put("orderNumber",orderNumber);
		msg.setContent(content.toJSONString());
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_PAYMENT);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 成为推荐主播
	 */
	public ImMessage voiceNotice(ImUser robot, Long destId, Integer status, Integer messageType,String failureReason) {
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
	 * 声聊文本消息
	 * @return
	 */
	public ImMessage voiceTextMsg (ImUser user, VoiceTextDTO voiceTextDTO) {
		ImMessage msg = new ImMessage();
		msg.setId(IdWorker.getId());
		msg.setDestId(voiceTextDTO.getVoiceChatUserId());
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(voiceTextDTO.getContent());
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(voiceTextDTO.getMessageType());
		msg.setMsgId(voiceTextDTO.getMsgId());
		msg.setSendTime(voiceTextDTO.getSendTime());
		msg.setExtra(voiceTextDTO.getExtra());
		msg.setReceiveTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 推送消息总数
	 */
	public ImMessage voiceMsgCountNotice(long userId, long totalCount) {
		ImMessage msg = new ImMessage();
		msg.setDestId(userId);
		msg.setFromId(IMConstants.ROBOT_ID);
		msg.setFromName(IMConstants.ROBOT_NAME);
		msg.setContent(totalCount + "");
		msg.setFromType(IMConstants.MSG_FROM_VOICE);
		msg.setMessageType(IMConstants.MSG_TYPE_VOICE_TOTAL_COUNT);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

}
