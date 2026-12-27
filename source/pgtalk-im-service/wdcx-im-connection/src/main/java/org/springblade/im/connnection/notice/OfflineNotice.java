package org.springblade.im.connnection.notice;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.shaded.com.google.common.collect.Lists;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Tyd
 * @date 2020/07/28 20:22
 */
@Slf4j
@Component
public class OfflineNotice {

	@Autowired
	private MsgManager msgManager;

	@Autowired
	private BladeStringRedis bladeRedis;

	@Autowired
	private ImSocketConfig imSocketConfig;

	@Autowired
	private EncryptUtil encryptUtil;

    public static final int LIST_LIMIT = 50;

    /**
     * 推送消息--子方法，并且成功后移除redis消息
     *
     * @param userId
     * @param client
     */
    public void sendAndRemoveNotice(long userId, SocketIOClient client, DeviceType deviceType) {
        List<String> list = msgManager.getOfflineNoticeList(userId);
        if (list != null) {
            for (int i = list.size() - 1; i >= 0; i--) {
                String jsonStr = list.get(i);
                ImMessage msg = JSONObject.parseObject(list.get(i), ImMessage.class);
                //  已经读的通知直接清除
                String noticeCache = msgManager.getOfflineNoticeMsg(userId, msg.getMsgId());
                if (StringUtils.isBlank(noticeCache)) {
                    bladeRedis.rPop(RedisConstant.OFFLINE_NOTICE + userId);
                    continue;
                }
                if (!MessageUtils.saveOfflineNoticeType(msg.getMessageType())) {
                    msgManager.removeOfflineNotice(userId, msg.getMsgId());
                    log.debug("消息通知不推送{}", msg.getMessageType());
                    continue;
                }
                // 消息去重
                if (msgManager.messageDeduplication(userId, msg.getMsgId(), msg.getMessageType(), JSONObject.toJSONString(msg))) {
                    msgManager.removeOfflineNotice(userId, msg.getMsgId());
                    continue;
                }
                String confirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(),deviceType);
                if (StringUtils.isNotBlank(confirmCache)) {
                    // 等待确认消息不做处理
                    continue;
                }
				msgManager.addConfirmMsg(userId, msg.getMsgId(), JSONObject.toJSONString(msg),deviceType);
                bladeRedis.rPop(RedisConstant.OFFLINE_NOTICE + userId);
                log.info("{}取通知出队列，开始推送消息，需要消息确认{}", userId, msg);
                client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
                    @Override
                    public void onSuccess(String result) {
						//确认收到消息后 清除缓存消息
                        if (StringUtils.isNotBlank(result)) {
                            JSONObject confirmMsg = JSONObject.parseObject(result);
                            String msgId = confirmMsg.get("msgId") != null ? confirmMsg.getString("msgId") : "";
                            long fromId = confirmMsg.get("fromId") != null ? confirmMsg.getLong("fromId") : 0;
                            String confirmCache = msgManager.getConfirmMsg(fromId, msgId,deviceType);
                            if (StringUtils.isNotBlank(confirmCache) && fromId > 0) {
                                log.info("用戶：{}收到通知, 清除离线通知=={}", fromId, jsonStr);
								msgManager.removeConfirmMsg(fromId, msgId,deviceType);
                            }
							msgManager.removeOfflineNotice(fromId, msgId);
                        }
                    }

                    @Override
                    public void onTimeout() {
                    }
                }, encryptUtil.encrypt(jsonStr, imSocketConfig.getChatSecretKey()));
            }
            if (!bladeRedis.exists(RedisConstant.OFFLINE_NOTICE + userId)) {
				bladeRedis.del(RedisConstant.OFFLINE_NOTICE_MSG + userId);
            }
        }
    }

    public void sendAndRemoveSystemOfflineNotice(long userId, SocketIOClient client, DeviceType deviceType) {
        List<ImMessage> messageList = new ArrayList<>();
        List<String> list = msgManager.getOfflineNoticeList(userId);
        if (list != null) {
            for (int i = list.size() - 1; i >= 0; i--) {
                String jsonStr = list.get(i);
                ImMessage msg = JSONObject.parseObject(jsonStr, ImMessage.class);
                //  已经读的通知直接清除
                String noticeCache = msgManager.getOfflineNoticeMsg(userId, msg.getMsgId());
                if (StringUtils.isBlank(noticeCache)) {
                    bladeRedis.rPop(RedisConstant.OFFLINE_NOTICE + userId);
                    continue;
                }
                if (!MessageUtils.saveOfflineNoticeType(msg.getMessageType())) {
                    msgManager.removeOfflineNotice(userId, msg.getMsgId());
                    log.debug("消息通知不推送{}", msg.getMessageType());
                    continue;
                }
                // 消息去重
                if (msgManager.messageDeduplication(userId, msg.getMsgId(), msg.getMessageType(), JSONObject.toJSONString(msg))) {
                    msgManager.removeOfflineNotice(userId, msg.getMsgId());
                    continue;
                }
                String confirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(),deviceType);
                if (StringUtils.isNotBlank(confirmCache)) {
                    // 等待确认消息不做处理
                    continue;
                }
                msgManager.addConfirmMsg(userId, msg.getMsgId(), JSONObject.toJSONString(msg),deviceType);
                if (messageList.size() >= LIST_LIMIT) {
                    sendSystemOfflineNotice(userId, client, deviceType, messageList);
                    bladeRedis.lTrim(RedisConstant.OFFLINE_NOTICE + userId, 0, -(LIST_LIMIT + 1));
                    messageList.clear();
                }
                messageList.add(msg);
            }
            if (messageList.size() > 0) {
                sendSystemOfflineNotice(userId, client, deviceType, messageList);
                bladeRedis.lTrim(RedisConstant.OFFLINE_NOTICE + userId, 0, -(messageList.size() + 1));
            }
            if (!bladeRedis.exists(RedisConstant.OFFLINE_NOTICE + userId)) {
                bladeRedis.del(RedisConstant.OFFLINE_NOTICE_MSG + userId);
            }
        }
    }

    private void sendSystemOfflineNotice(long userId, SocketIOClient client, DeviceType deviceType, List<ImMessage> messageList) {
        ImMessage noticeMessage = new ImMessage();
        noticeMessage.setFromId(userId);
        noticeMessage.setDestId(userId);
        noticeMessage.setContent(JSON.toJSONString(messageList));
        noticeMessage.setMessageType(IMConstants.MESSAGE_TYPE_OFFLINE_SYSTEM_MESSAGE);
        noticeMessage.setFromType(IMConstants.MSG_FROM_SYS);
        noticeMessage.setMsgId(StringUtil.randomUUID());
        noticeMessage.setSendTime(System.currentTimeMillis());
        log.info("{}取通知出队列，开始推送消息，需要消息确认:{}", userId, Func.toJson(noticeMessage));
        client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
            @Override
            public void onSuccess(String result) {
                //确认收到消息后 清除缓存消息
                if (StringUtils.isNotBlank(result)) {
                    messageList.forEach(item -> {
                        String msgId = item.getMsgId();
                        String confirmCache = msgManager.getConfirmMsg(userId, msgId, deviceType);
                        if (StringUtils.isNotBlank(confirmCache) && userId > 0) {
                            log.info("用戶：{}收到通知, 清除离线通知=={}", userId, Func.toJson(item));
                            msgManager.removeConfirmMsg(userId, msgId, deviceType);
                        }
                        msgManager.removeOfflineNotice(userId, msgId);
                    });
                }
            }

            @Override
            public void onTimeout() {
            }
        }, encryptUtil.encrypt(JSONObject.toJSONString(noticeMessage), imSocketConfig.getChatSecretKey()));
    }
}
