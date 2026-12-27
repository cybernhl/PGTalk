package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.voicechat.VoiceChatCacheManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.common.SingleMsgCounter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Tyd
 * @date 2021/07/09 11:01
 */
@Slf4j
@Service
public class MsgCounterService implements SingleMsgCounter {

    @Autowired
    private VoiceChatCacheManger voiceChatCacheManger;
    @Autowired
    private VoiceChatService voiceChatService;

    /**
     * 声聊文字消息
     *
     * @param message 消息
     * @param userId  用户id
     */
    @Override
    public void saveMsgCounter(ImMessage message, long userId, boolean isOnline) {
        log.info("用户：{},在线状态:{},消息存储计数:{}", userId, isOnline, JSONObject.toJSONString(message));
        voiceChatCacheManger.incrementSessionCount(userId, message.getFromId() + "-" + message.getDestId());

        if (message.getMessageType() != IMConstants.MSG_TYPE_VOICE_FINISH && message.getMessageType() != IMConstants.MSG_TYPE_VOICE_CONSUME) {
            voiceChatCacheManger.updateNewMsg(message.getDestId(), message.getFromId(), JSONObject.toJSONString(message));//更新接收者的最后一条消息
            voiceChatCacheManger.updateNewMsg(message.getFromId(), message.getDestId(), JSONObject.toJSONString(message)); // 更新发送者的最后一条消息
        }
        if (message.getMessageType() == IMConstants.VOICE_HANG_UP_THE_CALL) {
            voiceChatService.updateRoom(message.getDestId(), message.getFromId());
        }
    }

    /**
     * 是否是声聊文字聊天
     */
    public boolean isVoiceTextChat(ImMessage message) {
        // 语音
        return message.getMessageType() == IMConstants.MSG_TYPE_VOICE_TEXT // 文字
                || message.getMessageType() == IMConstants.MSG_TYPE_VOICE_IMAGE // 图片
                || message.getMessageType() == IMConstants.MSG_TYPE_VOICE_VOICE;
    }

    public boolean isPush(ImMessage message) {
        if (isVoiceTextChat(message)) {
            return true;
        }
        return message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST;
    }

    public boolean updateVoiceChatCount(ImMessage message) {
        if (isVoiceTextChat(message)) {
            return true;
        }
        Integer messageType = message.getMessageType();
        return messageType == IMConstants.MSG_TYPE_VOICE_CONSUME
                || messageType == IMConstants.MSG_TYPE_VOICE_FINISH
                || messageType == IMConstants.MSG_TYPE_VOICE_TEXT
                || messageType == IMConstants.MSG_TYPE_VOICE_IMAGE
                || messageType == IMConstants.MSG_TYPE_VOICE_VOICE
                || messageType == IMConstants.VOICE_HANG_UP_THE_CALL;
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
