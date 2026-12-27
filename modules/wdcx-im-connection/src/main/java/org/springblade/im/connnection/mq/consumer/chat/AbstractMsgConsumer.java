package org.springblade.im.connnection.mq.consumer.chat;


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
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.mq.ProducerManger;
import org.springblade.im.connnection.mq.consumer.DeviceTypeDeclare;
import org.springblade.im.connnection.mq.consumer.offline.OfflineMessageHandle;
import org.springblade.im.connnection.service.chat.ClientConnectService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.service.push.PushService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;

import java.io.IOException;
import java.util.Map;

/**
 * 转发消息, 开启10个线程消费
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Slf4j
public abstract class AbstractMsgConsumer implements IConsumer, DeviceTypeDeclare {

    @Autowired
    private ClientConnectService connectService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private ClientMapService clientMapService;

    @Autowired
    private PushService pushService;

	@Autowired
	private ImSocketConfig socketConfig;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private MsgManager msgManager;

    @Autowired
    private OfflineMessageHandle offlineMessageHandle;

    @Override
    public String getConsumerType() {
        return "转发消息消费者";
    }

    @Override
    @RabbitHandler
    public void process(@Payload byte[] data, @Headers Map<String, Object> headers, Channel channel) throws IOException {
        Long deliveryTag = (Long) headers.get(AmqpHeaders.DELIVERY_TAG);
        ForwardMessage mqMessage = SerializingUtil.deserialize(data,ForwardMessage.class);
        ImMessage msg = mqMessage.getImMessage();
        Action action = Action.REJECT;
        long userId = mqMessage.getClientUserId();
        try {
            SocketIOClient client = clientMapService.getClient(userId, getDeviceType());
            if (client != null) {
                try {
                    log.info("用户：{}, 设备类型：{} ,开始处理转发消息", userId, getDeviceType().getDesc());
                    action = forward(userId, msg, client, channel, deliveryTag);
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            } else {
                log.info("userId:{},设备类型: {} 找不到本机的socket连接,重新发送消息", userId, getDeviceType().getDesc());
                action = Action.RETRY;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        } finally {
            doAck(userId, action, channel, deliveryTag, msg);
        }
    }

    private Action forward(long userId, ImMessage msg, SocketIOClient client, Channel channel, Long deliveryTag) {
        if (log.isDebugEnabled()) {
            log.debug("转发消息：{}， 设备类型：{}", msg, getDeviceType().getValue());
        }
        if (connectService.isOffline(userId) && !MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
            log.info("消息离线不推送:{}", msg.getMessageType());
            return Action.ACCEPT;
        }
        String confirmCache = msgManager.getConfirmMsg(userId, msg.getMsgId(), getDeviceType());
        if (StringUtils.isNotBlank(confirmCache)) {
            // 等待确认消息不做处理
            log.info("消息等待确认中, 设备类型： {}", getDeviceType().getDesc());
            return Action.ACCEPT;
        }
		msgManager.addConfirmMsg(userId, msg.getMsgId(), JSONObject.toJSONString(msg),getDeviceType());
        client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
            @Override
            public void onSuccess(String result) {
                //确认收到消息后 清除缓存消息
                try {
                    if (StringUtils.isNotBlank(result)) {
                        JSONObject confirmMsg = JSONObject.parseObject(result);
                        String msgId = confirmMsg.get("msgId") != null ? String.valueOf(confirmMsg.get("msgId")) : "";
                        long fromId = confirmMsg.get("fromId") != null ? confirmMsg.getLong("fromId") : 0;
                        log.info("{}客户端收到消息: {}, 设备类型：{}", fromId, JSONObject.toJSONString(msg), getDeviceType().getDesc());
						msgManager.removeConfirmMsg(fromId, msgId,getDeviceType());
                    }
                } catch (Exception e) {
                    log.error("回调消息异常:" + e.getMessage(), e);
                } finally {
                    try {
                        doAck(userId, Action.ACCEPT, channel, deliveryTag, msg);
                    } catch (IOException e) {
                        log.error("回调消息异常:" + e.getMessage(), e);
                    }
                }
            }

            @Override
            public void onTimeout() {
                log.error("用户{}消息推送超时了==={}", userId, JSONObject.toJSONString(msg));
                try {
                    Action action;
                    if (connectService.isOffline(userId)) {
                        log.info("用户{}已离线不重试,设备类型：{}", userId, getDeviceType().getValue());
                        offlineMessageHandle.offlineMessageProcessing(userId, msg);
                        action = Action.ACCEPT;
                    } else {
                        log.info("用户{}发起重试,设备类型：{}", userId,getDeviceType().getValue());
                        action = Action.RETRY;
                    }
                    doAck(userId, action, channel, deliveryTag, msg);
                } catch (Exception e) {
                    log.error("转发消息超时:" + e.getMessage(), e);
                }
            }
        }, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
        return Action.CALL_BACK;
    }

    private void doAck(long userId, Action action, Channel channel, Long deliveryTag, ImMessage msg) throws IOException {
        String msgStr = JSONObject.toJSONString(msg);
        if (action == Action.ACCEPT) {
            log.debug("用户:{},成功消费消息，{}", userId, msgStr);
            channel.basicAck(deliveryTag, false);
        } else if (action == Action.REJECT) {
            log.debug("用户:{},拒绝消息,{}", userId, msgStr);
            channel.basicReject(deliveryTag, false);
        } else if (action == Action.RETRY) {
            if (IMConstants.MSG_TYPE_ONLINE == msg.getMessageType() || IMConstants.MSG_TYPE_OFFLINE == msg.getMessageType()) {
                channel.basicAck(deliveryTag, false);
                return;
            }
            log.debug("用户:{},消息重试:{}", userId, msgStr);
            producerManger.sendMsgRetry(userId, msg, 3, getDeviceType());
            channel.basicAck(deliveryTag, false);
        } else if (action == Action.CALL_BACK) {
            log.debug("用户:{},等待客户端回调确认消息,{}", userId, msgStr);
        } else {
            log.error("Unknown action: {}", action);
        }
    }
}
