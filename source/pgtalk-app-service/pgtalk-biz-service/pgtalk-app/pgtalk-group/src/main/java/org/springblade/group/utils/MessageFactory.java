package org.springblade.group.utils;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MessageFactory {

    /**
     * 有人加入了群
     *
     * @param fromId 加入人
     * @param destId 群id
     */
    public ImMessage joinedGroupNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setDestId(destId);
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setFromId(fromId);
        msg.setContent(Func.toJson(Kv.create().set("name", user.getNickName()).set("headUrl", user.getHeadUrl())));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_JOIN_GROUP);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 群名称被修改通知
     *
     * @param fromId 修改人
     * @param destId 群id
     */
    public ImMessage modifyGroupNotice(long fromId, long destId, String name, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(name);
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_MODIFY_GROUP);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setContent(name);
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 群成员修改了备注名通知
     *
     * @param fromId  修改人
     * @param destId  群id
     * @param comment 新备注
     */
    public ImMessage modifyGroupCommentNotice(long fromId, long destId, String comment, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setContent(comment);
        msg.setMessageType(IMConstants.MSG_TYPE_MODIFY_GROUP_COMMENT);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 有人退出了群
     *
     * @param fromId 退出人
     * @param destId 群id
     */
    public ImMessage quitGroupNotice(long fromId, long destId, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setContent(Func.toJson(Kv.create().set("name", user.getNickName()).set("headUrl", user.getHeadUrl())));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_QUIT_GROUP);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 有人被邀请加入了群
     *
     * @param fromId  被邀请人
     * @param destId  群id
     * @param adminId 邀请人的ID
     */
    public ImMessage inviteGroupNotice(long fromId, long destId, long adminId, ImUser user, String groupName) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(destId);
        msg.setFromId(fromId);
        Map<String, Object> content = Maps.newHashMap();
        content.put("name", user.getName());
        content.put("headUrl", user.getHeadUrl());
        content.put("adminId", adminId);
        content.put("groupName", groupName);
        msg.setContent(JSON.toJSONString(content));
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setMessageType(IMConstants.MSG_TYPE_INVITE_GROUP);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

    /**
     * 机器人通知入群成功
     *
     * @param robot  机器人
     * @param destId 群
     */
    public ImMessage createGroupSuccessNotice(ImUser robot, long destId) {
        ImMessage msg = new ImMessage();
        msg.setFromName(IMConstants.ROBOT_NAME);
        msg.setImageIconUrl(robot.getHeadUrl());
		Kv content = Kv.create()
			.set("msgType", "texttype")
			.set("MessageBubbleName", "")
			.set("msgString", "歡迎大家現在開始聊天吧~");
        msg.setContent(Func.toJson(content));
        msg.setDestId(destId);
        msg.setFromId(robot.getId());
        msg.setFromType(IMConstants.MSG_FROM_GROUP);
        msg.setMessageType(IMConstants.MSG_TYPE_EMOJI_YUN);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }


    /**
     * 群通知发送
     *
     * @param fromId  通知发送者
     * @param destId  群id
     * @param content 消息体
     * @
     */
    public ImMessage modifyGroupNoticeCommon(long fromId, long destId, String content, Integer msgType, ImUser user) {
        ImMessage msg = new ImMessage();
        msg.setFromName(user.getNickName());
        msg.setImageIconUrl(user.getHeadUrl());
        msg.setDestId(destId);
        msg.setFromId(fromId);
        msg.setFromType(IMConstants.MSG_FROM_SYS);
        msg.setContent(content);
        msg.setMessageType(msgType);
        msg.setMsgId(StringUtil.randomUUID());
        msg.setSendTime(System.currentTimeMillis());
        return msg;
    }

	/**
	 * 邀请入群链接
	 */
	public ImMessage inviteGroupNotice(ImUser user, long destId, String content) {
		ImMessage msg = new ImMessage();
		msg.setDestId(destId);
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(content);
		msg.setFromType(IMConstants.MSG_FROM_P2P);
		msg.setMessageType(IMConstants.MESSAGE_GROUP_QRCODE_YAOQING);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}

	/**
	 * 通知申请人加群成功
	 *
	 * @param user  申请人
	 * @param destId  群id
	 * @param adminId 邀请人的ID
	 */
	public ImMessage joinGroupSuccessNotice(ImUser user, long destId, long adminId, String groupName) {
		ImMessage msg = new ImMessage();
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setDestId(destId);
		msg.setFromId(user.getId());
		msg.setContent(JSON.toJSONString(Kv.create().set("adminId", adminId).set("groupName", groupName)));
		msg.setFromType(IMConstants.MSG_FROM_GROUP);
		msg.setMessageType(IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}


	public ImMessage withdrawMsg(ImUser user, Long destId, ImMessage sourceMsg) {
		Kv content = Kv.create()
			.set("msgid", sourceMsg.getMsgId())
			.set("type", sourceMsg.getMessageType())
			.set("msgString", sourceMsg.getContent())
			.set("WithdrawMessage", Func.toJson(Kv.create().set("messageType", sourceMsg.getMessageType()).set("content", sourceMsg.getContent())));
		ImMessage msg = new ImMessage();
		msg.setFromId(user.getId());
		msg.setFromName(user.getNickName());
		msg.setImageIconUrl(user.getHeadUrl());
		msg.setContent(Func.toJson(content));
		msg.setDestId(destId);
		msg.setFromType(IMConstants.MSG_FROM_P2P);
		msg.setMessageType(IMConstants.MSG_TYPE_REBACK);
		msg.setMsgId(StringUtil.randomUUID());
		msg.setSendTime(System.currentTimeMillis());
		return msg;
	}
}
