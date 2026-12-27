package org.springblade.im.dispatcher.service;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.friend.FriendManager;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.push.common.SingleMsgCounter;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Tyd
 * @date 2021/07/09 10:50
 */
@Slf4j
@Service
public class MsgCounterService implements SingleMsgCounter {

    @Autowired
    private MsgManager msgManager;
    @Autowired
    private FriendManager friendManager;
    @Autowired
    private UserRedisMap userRedisMap;
    @Autowired
    private ProducerManger producerManger;

    /**
     * 云存储消息，计数器计算
     *
     * @param message 消息
     * @param userId  用户id
     */
    @Override
    public void saveMsgCounter(ImMessage message, long userId, boolean isOnline) {
        log.info("用户：{},在线状态:{},云存储计数===={}", userId, isOnline, JSONObject.toJSONString(message));
        if (!MessageUtils.saveOfflineMessageType(message.getMessageType())) {
            log.info("{}======================离线消息不存储该消息======================{}", userId, message.getMessageType());
            return;
        }
        // 加入通知类消息或撤回消息
        String confirmCache = msgManager.getOfflineNoticeMsg(userId, message.getMsgId());
        if (StringUtils.isNotBlank(confirmCache)) {
            log.info("该条通知已存储");
            return;
        }
        if (!isOnline && MessageUtils.saveOfflineNoticeType(message.getMessageType())) {
            msgManager.addOfflineNoticeMsg(userId, message.getMsgId(), JSONObject.toJSONString(message));
        }
    }

    /**
     * 发送好友上线通知
     *
     * @param userId
     * @param device
     */
    public void sendOnlineNotice(long userId, int device) {
        Map<String, String> map = friendManager.getAllFriend(userId);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            Long destId = Long.parseLong(entry.getKey());
            if (userId == destId) {
                continue;
            }
            JSONObject jsonObject = JSONObject.parseObject(entry.getValue());
            ImMessage msg = new ImMessage();
            msg.setDestId(destId);
            msg.setFromId(userId);
            msg.setFromName(StringUtils.defaultString(jsonObject.getString("remark"), jsonObject.getString("nickName")));
            msg.setDevType(device);
            msg.setImageIconUrl("");
            msg.setContent("{\"friendId\":" + userId + ",\"nickName\":\"" + msg.getFromName() + "\",\"time\":\"" + System.currentTimeMillis() + "\"}");
            msg.setFromType(IMConstants.MSG_FROM_SYS);
            msg.setMessageType(IMConstants.MSG_TYPE_ONLINE);
            msg.setMsgId(StringUtil.randomUUID());
            msg.setSendTime(System.currentTimeMillis());

            String mobileIp = userRedisMap.getUserIp(destId, DeviceType.MOBILE);
            if (org.apache.commons.lang3.StringUtils.isNotBlank(mobileIp)) {
                log.info("好友上线通知,在线用户id:{}，消息：{}", destId, JSONObject.toJSONString(msg));
                producerManger.sendForwardMsgToClient(destId, msg, mobileIp);
            } else {
                log.info("用户id:{}已离线，上线通知不提醒", destId);
            }
        }
    }

    /**
     * 发送好友离线通知
     *
     * @param userId
     * @param device
     */
    public void sendOfflineNotice(long userId, int device) {
        Map<String, String> map = friendManager.getAllFriend(userId);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            Long destId = Long.parseLong(entry.getKey());
            if (userId == destId) {
                continue;
            }
            JSONObject jsonObject = JSONObject.parseObject(entry.getValue());
            ImMessage msg = new ImMessage();
            msg.setDestId(destId);
            msg.setFromId(userId);
            msg.setFromName(StringUtils.defaultString(jsonObject.getString("remark"), jsonObject.getString("nickName")));
            msg.setDevType(device);
            msg.setImageIconUrl("");
            msg.setContent("{\"friendId\":" + userId + ",\"nickName\":\"" + msg.getFromName() + "\",\"time\":\"" + System.currentTimeMillis() + "\"}");
            msg.setFromType(IMConstants.MSG_FROM_SYS);
            msg.setMessageType(IMConstants.MSG_TYPE_OFFLINE);
            msg.setMsgId(StringUtil.randomUUID());
            msg.setSendTime(System.currentTimeMillis());
            String mobileIp = userRedisMap.getUserIp(destId, DeviceType.MOBILE);
            if (org.apache.commons.lang3.StringUtils.isNotBlank(mobileIp)) {
                log.info("好友离线通知,在线用户id:{}，消息：{}", destId, JSONObject.toJSONString(msg));
                producerManger.sendForwardMsgToClient(destId, msg, mobileIp);
            } else {
                log.info("用户id:{}已离线，离线通知不提醒", destId);
            }
        }
    }
}
