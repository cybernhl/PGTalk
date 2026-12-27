package org.springblade.friend.utils;

import com.alibaba.fastjson.JSONObject;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.friend.config.FriendConfig;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MessageFactory {

	@Autowired
	private FriendConfig friendConfig;

    /**
     * 好友解除好友关系
     *
     * @param fromId
     * @param destId
     */
    public ImMessage delFriendNotice(long fromId, long destId) {
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_DEL_FRIEND);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 有人请求加好友
     *
     * @param fromId 请求人
     * @param destId 被请求人
     */
    public ImMessage friendReqNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
		JSONObject content = new JSONObject();
		content.put("name", user.getName());
		content.put("headUrl", user.getHeadUrl());
		content.put("isOfficialStar", Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
		msg.setContent(content.toJSONString());
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_FRIEND_REQ);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 自动加为好友时通知双方
     *
     * @param fromId 同意的人
     * @param destId 被同意的人
     */
    public ImMessage friendNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent("{\"name\":\"" + user.getName() + "\",\"headUrl\":\"" + user.getHeadUrl() + "\"}");
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_AUTO_FRIEND);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 请求好友通过
     *
     * @param fromId 同意的人
     * @param destId 被同意的人
     */
    public ImMessage acceptFriendNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent("{\"name\":\"" + user.getName() + "\",\"headUrl\":\"" + user.getHeadUrl() + "\"}");
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_ACCEPT_FRIEND);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 请求好友通过
     *
     * @param fromId 同意的人
     * @param destId 被同意的人
     */
    public ImMessage rejectFriendNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setContent("{\"name\":\"" + user.getName() + "\",\"headUrl\":\"" + user.getHeadUrl() + "\"}");
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_REJECT_FRIEND);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 请求好友通过后提醒
     *
     * @param fromId 同意的人
     * @param destId 被同意的人
     */
    public ImMessage acceptFriendSuccessNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent("{\"msgType\":\"texttype\",\"MessageBubbleName\":\"\",\"msgString\":\"我通過了你的好友申請，現在開始聊天吧~\"}");
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_P2P);
        msg.setMessageType(IMConstants.MSG_TYPE_EMOJI_YUN);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	/**
	 * 截屏通知
	 * @param fromId
	 * @param destId
	 * @param fromUser
	 * @param content
	 * @return
	 */
	public ImMessage screenNotice(long fromId, long destId, ImUser fromUser, String content) {
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(fromId);
		msg.setFromName(fromUser.getNickName());
		msg.setImageIconUrl(fromUser.getHeadUrl());
		msg.setContent(content);
		msg.setFromType(IMConstants.MSG_FROM_SYS);
		msg.setMessageType(IMConstants.MSG_OF_P2P_SCREEN);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 加好友成功提醒
	 *
	 * @param fromId 被同意的人
	 * @param destId 同意的人
	 */
	public ImMessage addFriendSuccessNotice(long fromId, long destId, ImUser user) {
		ImMessage msg = new ImMessage();
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent("您已添加對方為好友，現在開始聊天吧~");
		msg.setDestId(destId);
		msg.setFromId(fromId);
		msg.setFromType(IMConstants.MSG_FROM_P2P);
		msg.setMessageType(IMConstants.MSG_TYPE_FRIEND_APPLY_PASS_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
