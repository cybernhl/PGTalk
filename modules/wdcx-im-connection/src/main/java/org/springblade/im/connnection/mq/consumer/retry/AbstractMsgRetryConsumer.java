package org.springblade.im.connnection.mq.consumer.retry;


import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.constant.Action;
import org.springblade.common.mq.consumer.IConsumer;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.mq.ProducerManger;
import org.springblade.im.connnection.mq.consumer.DeviceTypeDeclare;
import org.springblade.im.connnection.mq.consumer.offline.OfflineMessageHandle;
import org.springblade.im.connnection.service.chat.ClientConnectService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息重试
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Slf4j
public abstract class AbstractMsgRetryConsumer implements IConsumer, DeviceTypeDeclare {

    @Autowired
    private ClientConnectService connectService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private ClientMapService clientMapService;

    @Autowired
    private MsgManager msgManager;

    @Autowired
    private ImSocketConfig imSocketConfig;

    @Autowired
    private EncryptUtil encryptUtil;

    @Autowired
    private OfflineMessageHandle offlineMessageHandle;

    @Autowired
    private BladeStringRedis bladeStringRedis;

    /**
     * 重试
     */
    protected final Map<String, Integer> retryCountData = new ConcurrentHashMap<>();

    @Override
    public String getConsumerType() {
        return "消息重试消费者";
    }

    @Override
    @RabbitHandler
    public void process(@Payload byte[] data, @Headers Map<String, Object> headers, Channel channel) throws IOException {
        Long deliveryTag = (Long) headers.get(AmqpHeaders.DELIVERY_TAG);
        ForwardMessage mqMessage = SerializingUtil.deserialize(data, ForwardMessage.class);
        ImMessage msg = mqMessage.getImMessage();
        long userId = mqMessage.getClientUserId();
        Action action = Action.RETRY;
        try {
            SocketIOClient client = clientMapService.getClient(userId, getDeviceType());
            if (client != null) {
                try {
                    log.info("用户:{},设备类型：{},开始处理重试消息", userId, getDeviceType().getValue());
                    action = forward(userId, msg, client, channel, deliveryTag);
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            } else if (connectService.isOffline(userId)) {
                log.info("用户:{},设备类型：{}， 已离线不继续重试", userId, getDeviceType().getValue());
                offlineMessageHandle.offlineMessageProcessing(userId, msg);
                action = Action.ACCEPT;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        } finally {
            doAck(userId, action, channel, deliveryTag, msg, getDeviceType());
        }
    }

    private Action forward(long userId, ImMessage msg, SocketIOClient client, Channel channel, Long deliveryTag) {
        if (log.isDebugEnabled()) {
            log.debug("消息重试：{},设备类型： {}", msg, getDeviceType().getDesc());
        }
        if (connectService.isOffline(userId) && !MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
            log.info("重试消息离线不推送:{}", msg.getMessageType());
            return Action.ACCEPT;
        }
        if (MessageUtils.isVoiceCalls(msg.getMessageType())) {
            Long fromId = msg.getFromId();
            Long destId = msg.getDestId();
            String content = msg.getContent();
            String[] split = content.split("_");
            if (split.length > 3) {
                String timestamp = split[3];
                String callCancelKey = "CallCancel:" + fromId + StringPool.COLON + destId;
                String timestampCache = bladeStringRedis.get(callCancelKey);
                if (Func.isNotBlank(timestamp) && timestamp.equals(timestampCache)) {
                    log.info("{}撥打給{}通話已掛斷,不加入離線通話隊列", fromId, destId);
                    bladeStringRedis.del(callCancelKey);
                    return Action.ACCEPT;
                }
            }
            String callConfirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(), getDeviceType());
            if (StringUtils.isBlank(callConfirmCache)) {
                log.info("通話消息已確認不推送:{}", Func.toJson(msg));
                return Action.ACCEPT;
            }
        }
        if (MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
            String confirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(), getDeviceType());
            if (StringUtils.isBlank(confirmCache)) {
                log.info("離線存儲消息已確認不推送:{}", Func.toJson(msg));
                return Action.ACCEPT;
            }
        }
        client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
            @Override
            public void onSuccess(String result) {
                //确认收到消息后 清除缓存消息
                try {
                    if (StringUtils.isNotBlank(result)) {
                        JSONObject confirmMsg = JSONObject.parseObject(result);
                        String msgId = confirmMsg.get("msgId") != null ? String.valueOf(confirmMsg.get("msgId")) : "";
                        long fromId = confirmMsg.get("fromId") != null ? confirmMsg.getLong("fromId") : 0;
                        log.info("{}收到{}重试消息: {}", fromId, getDeviceType().getDesc(), JSONObject.toJSONString(msg));
                        msgManager.removeConfirmMsg(fromId, msgId, getDeviceType());
                    }
                } catch (Exception e) {
                    log.error("回调消息异常:" + e.getMessage(), e);
                } finally {
                    try {
                        doAck(userId, Action.ACCEPT, channel, deliveryTag, msg, getDeviceType());
                    } catch (IOException e) {
                        log.error("重试消息确认异常:" + e.getMessage(), e);
                    }
                }
            }

            @Override
            public void onTimeout() {
                log.error("用户{},{}重试消息推送超时了==={}", userId, getDeviceType().getDesc(), JSONObject.toJSONString(msg));
                try {
                    Action action;
                    if (connectService.isOffline(userId)) {
                        log.info("用户{}在{}已离线不重试", userId, getDeviceType().getDesc());
                        offlineMessageHandle.offlineMessageProcessing(userId, msg);
                        action = Action.ACCEPT;
                    } else {
                        log.info("用户{}在{}发起重试", userId, getDeviceType().getDesc());
                        action = Action.RETRY;
                    }
                    doAck(userId, action, channel, deliveryTag, msg, getDeviceType());
                } catch (Exception e) {
                    log.error("转发消息超时:" + e.getMessage(), e);
                }
            }
        }, encryptUtil.encrypt(JSONObject.toJSONString(msg), imSocketConfig.getChatSecretKey()));

        return Action.CALL_BACK;
    }

    private void doAck(long userId, Action action, Channel channel, Long deliveryTag, ImMessage msg, DeviceType deviceType) throws IOException {
        String msgStr = JSONObject.toJSONString(msg);
        if (action == Action.ACCEPT) {
            log.debug("用户:{},成功消费重试消息，{}", userId, msgStr);
            channel.basicAck(deliveryTag, false);
        } else if (action == Action.REJECT) {
            log.debug("用户:{},拒绝重试消息,{}", userId, msgStr);
            channel.basicReject(deliveryTag, false);
        } else if (action == Action.RETRY) {
            String key = userId + "_" + msg.getMessageType() + "_" + msg.getMsgId();
            if (retryCountData.containsKey(key)) {
                int tryCount = retryCountData.get(key);
                if (tryCount >= 5) {
                    log.info("{}.用户:{},消息重试次数大于最大次数：{}", tryCount, userId, msgStr);
                    retryCountData.remove(key);
                    if (connectService.isOffline(userId)) {
                        offlineMessageHandle.offlineMessageProcessing(userId, msg);
                    }
                    channel.basicAck(deliveryTag, false);
                } else {
                    log.info("{}.用户:{},在{} 消息重试:{}", tryCount, userId, getDeviceType().getDesc(), msgStr);
                    retryCountData.put(key, ++tryCount);
                    producerManger.sendMsgRetry(userId, msg, tryCount * 3, deviceType);
                    channel.basicAck(deliveryTag, false);
                }
            } else {
                log.info("1.用户:{},在{}消息重试:{}", userId, getDeviceType().getDesc(), msgStr);
                retryCountData.put(key, 1);
                producerManger.sendMsgRetry(userId, msg, 3, deviceType);
                channel.basicAck(deliveryTag, false);
            }
        } else if (action == Action.CALL_BACK) {
            log.debug("用户:{},等待客户端回调确认重试消息,{}", userId, msgStr);
        } else {
            log.error("Unknown action: {}", action);
        }
    }
}
