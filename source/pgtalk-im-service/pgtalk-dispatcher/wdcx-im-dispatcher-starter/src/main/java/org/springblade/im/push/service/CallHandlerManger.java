package org.springblade.im.push.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.im.cache.voice.GroupMemberVoiceCacheManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 音视频通话消息处理类
 *
 * @author Tyd
 * @date 2020/07/20 14:22
 */
@Slf4j
@Component
public class CallHandlerManger {

    @Autowired
    private UserCacheManger userCacheManger;
    @Autowired
    private BladeStringRedis bladeStringRedis;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private ChatHandlerManager chatHandlerManager;
    @Autowired
    private FriendFromNameService friendFromNameService;
    @Autowired
    private GroupMemberVoiceCacheManager groupMemberVoiceCacheManager;

    /**
     * 处理离线语音视频
     *
     * @author Tyd
     * @date 2020/3/20 10:18
     */
    public void handlingP2pOfflineVoiceAndVideo(ImMessage data, boolean isOnline) {

        String fromId = String.valueOf(data.getFromId());
        String destId = String.valueOf(data.getDestId());
        String voiceVideoKey = "voice_video_" + destId;

        if (data.getMessageType() == IMConstants.TO_MESSAGE_TYPE_CANCEL_VOICE_VIDEO
                || data.getMessageType() == IMConstants.HANG_UP_THE_CALL
                || data.getMessageType() == IMConstants.TO_MESSAGE_TYPE_REFUSE_VOICE_REQUEST
                || data.getMessageType() == IMConstants.TO_MESSAGE_TYPE_REFUSE_VIDEO_REQUEST
                || data.getMessageType() == IMConstants.TO_MESSAGE_TYPE_REFUSE_CHANGE_VOICE_TRY_TO_VIDEO_REQUEST
                || data.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_CANCEL_VOICE_VOICE
                || data.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_CANCEL_VOICE_VIDEO
                || data.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_REFUSE_VIDEO_REQUEST
                || data.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_REFUSE_VOICE_REQUEST) {
            // 移除队列
            bladeStringRedis.hDel(voiceVideoKey, fromId + StringPool.UNDERSCORE + data.getFromType());
            if (data.getMessageType() != IMConstants.HANG_UP_THE_CALL) {
                String content = data.getContent();
                String[] split = content.split("_");
                if (split.length > 3) {
                    String timestamp = split[3];
                    String callCancelKey = "CallCancel:" + fromId + StringPool.COLON + destId;
                    bladeStringRedis.setEx(callCancelKey, timestamp, TimeUnit.MINUTES.toSeconds(1));
                }
            }
            log.info("用户:{}挂断与{}通话,移除離線語音隊列", fromId, destId);
            return;
        }

        if (isOnline) {
            return;
        }

        // 若是语音视频消息 加入未接队列
        if (MessageUtils.isVoiceCalls(data.getMessageType())) {
            bladeStringRedis.hSet(voiceVideoKey, fromId + StringPool.UNDERSCORE + data.getFromType(), JSONObject.toJSONString(data));
            bladeStringRedis.expire(voiceVideoKey, TimeUnit.MINUTES.toSeconds(1));
        }
    }

    /**
     * 处理群组离线语音视频
     *
     * @author Tyd
     * @date 2020/3/20 10:18
     */
    public void handlingGroupOfflineVoiceAndVideo(ImMessage data) {
        Long fromId = data.getFromId();
        Long destId = data.getDestId();
        String content = data.getContent();
        String multiplayerVoiceVideoKey = "multiplayer_voice_video_" + destId;
        // 群通話銷毀清除通話狀態
        if (data.getMessageType() == IMConstants.AUDIO_VIDEO_166) {
            String result = bladeStringRedis.get(multiplayerVoiceVideoKey);
            if (StringUtils.isNotBlank(result)) {
                JSONArray invite = JSONArray.parseArray(result);
                for (int i = 0; i < invite.size(); i++) {
                    String userId = invite.getString(i);
                    String voiceVideoKey = "voice_video_" + userId;
                    bladeStringRedis.hDel(voiceVideoKey, destId + StringPool.UNDERSCORE + data.getFromType());
                }
                bladeStringRedis.del(multiplayerVoiceVideoKey);
            }
            groupMemberVoiceCacheManager.destroyGroupVoice(destId);
        }
        // 群成員加入頻道
        if (data.getMessageType() == IMConstants.AUDIO_VIDEO_171) {
            log.info("群組：{}成員：{}加入多人語音", destId, fromId);
            groupMemberVoiceCacheManager.updateGroupVoiceMemberByJoinCall(destId, fromId, 1);
        }
        // 群成員退出頻道
        if (data.getMessageType() == IMConstants.AUDIO_VIDEO_168) {
            log.info("群組：{}成員：{}離開多人語音", destId, fromId);
            groupMemberVoiceCacheManager.updateGroupVoiceMemberByJoinCall(destId, fromId, 0);
        }
        // 群成員禁言
        if (data.getMessageType() == IMConstants.MSG_TYPE_NOT_YET_GROUP_VOICE_MUTE) {
            JSONObject jsonObject = JSONObject.parseObject(content);
            Integer mute = Func.toInt(jsonObject.getOrDefault("mute", 0));
            Long userId = Func.toLong(jsonObject.getOrDefault("userId", 0));
            groupMemberVoiceCacheManager.updateGroupVoiceMemberByMute(destId, userId, mute);
        }
        // 群成員未進入頻道掛斷通話 清理通話
        if (data.getMessageType() == IMConstants.MSG_TYPE_NOT_YET_JOIN_CHANNEL_HANG_UP) {
            String voiceVideoKey = "voice_video_" + fromId;
            bladeStringRedis.hDel(voiceVideoKey, destId + StringPool.UNDERSCORE + data.getFromType());
        }
        // 若是群语音视频消息 加入未接队列
        if (MessageUtils.isMultipleVoiceCalls(data.getMessageType())) {
            JSONObject jsonObject = JSONObject.parseObject(content);
            JSONArray invite = jsonObject.getJSONArray("invite");
            bladeStringRedis.set(multiplayerVoiceVideoKey, invite.toJSONString());
            bladeStringRedis.expire(multiplayerVoiceVideoKey, TimeUnit.HOURS.toSeconds(6));
			groupMemberVoiceCacheManager.saveGroupVoiceMember(destId, fromId, 0, 1);
        }
    }


    /**
     * 处理语音视频忙线
     *
     * @author Tyd
     * @date 2020/3/20 10:18
     */
    public boolean handlingVoiceAndVideoBusyLine(ImMessage message, Map<DeviceType, String> serverIp) {
        ImMessage data = JSONObject.parseObject(Func.toJson(message), ImMessage.class);
        String fromId = String.valueOf(message.getFromId());
        String destId = String.valueOf(message.getDestId());

        String voiceVideoKey = "voice_video_calling";
        String voiceVideoWaitKey = "voice_video_waiting:";

        // 挂断移除通话队列
        if (message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_CANCEL_VOICE_VIDEO
                || message.getMessageType() == IMConstants.HANG_UP_THE_CALL
                || message.getMessageType() == IMConstants.VOICE_BUSY
                || message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_REFUSE_VOICE_REQUEST
                || message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_REFUSE_VIDEO_REQUEST
                || message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_REFUSE_CHANGE_VOICE_TRY_TO_VIDEO_REQUEST
                || message.getMessageType() == IMConstants.VOICE_HANG_UP_THE_CALL
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_CANCEL_VOICE_VIDEO
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_CANCEL_VOICE_VOICE
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_REFUSE_VOICE_REQUEST
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_REFUSE_VIDEO_REQUEST) {
            // 清理等待队列
            Long delWait = bladeStringRedis.del(voiceVideoWaitKey + fromId, voiceVideoWaitKey + destId);
            // 清理通话队列
            Long delCalling = bladeStringRedis.hDel(voiceVideoKey, fromId, destId);
            log.info("用户:{}挂断与{}通话======={},{}", fromId, destId, delWait, delCalling);
            return true;
        }

        if (message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST
                || message.getMessageType() == IMConstants.TO_MESSAGE_TYPE_AGREE_VIDEO_REQUEST
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST
                || message.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_AGREE_VIDEO_REQUEST) {
            String destWait = bladeStringRedis.get(voiceVideoWaitKey + destId);
            if (Func.isNotBlank(destWait)) {
                log.info("用户：{}, 接听{}通话,加入通话中队列", fromId, destId);
                // 加入通话队列 content 內容 VoiceVideo_撥打方_接聽方_撥打通話時間戳 範例：VoiceVideo_85611_21942_1657608017732
                Map<String, String> resultMap = Maps.newHashMap();
                resultMap.put(fromId, message.getContent());
                resultMap.put(destId, message.getContent());
                bladeStringRedis.hMset(voiceVideoKey, resultMap);
            }
            // 接通移除等待队列
            Long delWaitStatus = bladeStringRedis.del(voiceVideoWaitKey + fromId, voiceVideoWaitKey + destId);
            log.info("用户：{}, 接听{}通话,清除等待通话状态======{}", fromId, destId, delWaitStatus);
            return true;
        }

        if (MessageUtils.isVoiceCalls(data.getMessageType())) {
            String result = bladeStringRedis.get(RedisConstant.LIVE_ANCHOR + destId);
            // 若是直播中直接提示忙线
            if (StringUtils.isNotBlank(result)) {
                log.info("用户:{}正在直播中,提示用户:{}忙线", destId, fromId);
                sendBusyMessage(message, serverIp);
                return false;
            }

            result = bladeStringRedis.hGet(voiceVideoKey, destId);
            // 若是通话中直接提示忙线
            if (StringUtils.isNotBlank(result)) {
                log.info("用户:{}正在通话中,提示用户:{}忙线", destId, fromId);
                sendBusyMessage(message, serverIp);
                return false;
            }
            if (checkOtherSideWaiting(serverIp, data, fromId, destId, voiceVideoWaitKey)) {
                return false;
            }
            if (checkSelfIsThereAnyoneCalling(message, serverIp, data, fromId, voiceVideoWaitKey)) {
                return true;
            }
            // 加入队列
            bladeStringRedis.setEx(voiceVideoWaitKey + fromId, message.getContent(), TimeUnit.MINUTES.toSeconds(1));
            bladeStringRedis.setEx(voiceVideoWaitKey + destId, message.getContent(), TimeUnit.MINUTES.toSeconds(1));
            return true;
        }
        return true;
    }

    /**
     * 校驗是否有其他用戶撥打給自己
     */
    private boolean checkSelfIsThereAnyoneCalling(ImMessage message, Map<DeviceType, String> serverIp, ImMessage data, String fromId, String voiceVideoWaitKey) {
        String fromUserWaiting = bladeStringRedis.get(voiceVideoWaitKey + fromId);
        if (StringUtils.isNotBlank(fromUserWaiting)) {
            String[] split = Func.split(fromUserWaiting, "_");
            // 撥打方用戶
            long dialUserId;
            if (split.length > 2) {
                dialUserId = Func.toLong(split[1]);
            } else {
                dialUserId = Func.toLong(split[0]);
            }
            log.info("用户:{}正在拨打电话给用户:{}", dialUserId, fromId);
            data.setFromId(dialUserId);
            data.setDestId(message.getFromId());
            data.setFromName(friendFromNameService.getFromName(dialUserId, message.getFromId(), friendFromNameService.queryUserNickName(dialUserId)));
            data.setMsgId(StringUtil.randomUUID());
            sendBusyMessage(data, serverIp);
            bladeStringRedis.del(voiceVideoWaitKey + fromId, voiceVideoWaitKey + dialUserId);
            return true;
        }
        return false;
    }

    /**
     * 校驗對方是否有在等待接通中
     */
    @RedisLock(value = "CheckOtherSideWaitingLock:", param = "#destId")
    private boolean checkOtherSideWaiting(Map<DeviceType, String> serverIp, ImMessage data, String fromId, String destId, String voiceVideoWaitKey) {
        String destUserWaiting = bladeStringRedis.get(voiceVideoWaitKey + destId);
        if (StringUtils.isNotBlank(destUserWaiting)) {
            String[] split = Func.split(destUserWaiting, "_");
            // 接聽方用戶
            String answerUserId;
            if (split.length > 2) {
                answerUserId = split[2];
            } else {
                answerUserId = split[0];
            }
            if (answerUserId.equals(fromId)) {
                log.info("用户:{}与用户:{}互拨中", destId, fromId);
                sendBusyMessage(data, serverIp);
                // 移除队列
                bladeStringRedis.del(voiceVideoWaitKey + fromId, voiceVideoWaitKey + destId);
                return true;
            }
            log.info("用户:{}正在等待接通中,提示用户:{}忙线", destId, fromId);
            sendBusyMessage(data, serverIp);
            return true;
        }
        return false;
    }

    /**
     * 忙线消息
     * @param message
     * @param toIp
     */
    private void sendBusyMessage(ImMessage message, Map<DeviceType, String> toIp) {
        Long fromId = message.getFromId();
        Long destId = message.getDestId();
        message.setMessageType(IMConstants.VOICE_BUSY);

        Map<DeviceType, String> fromIp = userCacheManger.getOnlineServerIp(fromId);
        // 转回给通话发起者
        chatHandlerManager.sendForwardMsgAndGetOnline(fromId, message, fromIp);

        // 转给对方
        chatHandlerManager.sendForwardMsgAndGetOnline(destId, message, toIp);

        // 轉雲端存儲
        producerManger.sendStoreMsgToCloud(message);
    }

    /**
     * 接听消息
     * @param message
     * @param toIp
     */
    private void buildAnswerMessage(ImMessage message, Map<DeviceType, String> toIp) {
        Long fromId = message.getFromId();
        Long destId = message.getDestId();

        ImMessage fromMessage = new ImMessage();
        BeanUtil.copy(message, fromMessage);
        fromMessage.setFromId(destId);
        fromMessage.setDestId(fromId);
        fromMessage.setMessageType(IMConstants.TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST);

        // 转回给通话发起者
        Map<DeviceType, String> fromIp = userCacheManger.getOnlineServerIp(fromId);
        chatHandlerManager.sendForwardMsgAndGetOnline(fromId, fromMessage, fromIp);

        // 转给对方
        message.setMessageType(IMConstants.TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST);
        chatHandlerManager.sendForwardMsgAndGetOnline(destId, message, toIp);
    }
}
