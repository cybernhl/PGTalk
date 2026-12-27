package org.springblade.im.connnection.event;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckRequest;
import com.corundumstudio.socketio.SocketIOClient;
import com.corundumstudio.socketio.annotation.OnConnect;
import com.corundumstudio.socketio.annotation.OnDisconnect;
import com.corundumstudio.socketio.annotation.OnEvent;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.event.handler.ConnectHandler;
import org.springblade.im.connnection.event.handler.DisconnectHandler;
import org.springblade.im.connnection.event.handler.HeatbeatHandler;
import org.springblade.im.connnection.event.handler.MessageHandler;
import org.springblade.im.connnection.event.model.MessageForward;
import org.springblade.im.connnection.service.chat.ChatService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Tyd
 * @date 2020/08/03 9:10
 */
@Component
@Slf4j
public class MessageEvent {

    @Autowired
    private ConnectHandler connectHandler;

    @Autowired
    private HeatbeatHandler heatbeatHandler;

    @Autowired
    private DisconnectHandler disconnectHandler;

    @Autowired
    private MessageHandler messageHandler;

    @Autowired
    private ChatService chatService;

	@Autowired
	private ImSocketConfig imSocketConfig;

	@Autowired
	private EncryptUtil encryptUtil;

    /**
     * 上线
     */
    @OnConnect
    public void onConnect(SocketIOClient client) {
        connectHandler.onConnect(client);
    }

    /**
     * 心跳
     */
    @OnEvent(value = IMConstants.IM_EVENT_HEART)
    public void onEventHeart(SocketIOClient client, AckRequest ackRequest, ImMessage data) {
        heatbeatHandler.onEventHeart(client, ackRequest, data);
    }

    /**
     * 客户端关闭
     */
    @OnDisconnect
    public void onDisconnect(SocketIOClient client) {
        disconnectHandler.onDisconnect(client);
    }

    /**
     * 聊天
     *
     * @param client     　客户端信息
     * @param ackRequest 请求信息
     * @param dataStr    　客户端发送数据
     */
    @OnEvent(value = IMConstants.IM_EVENT_CHAT)
    public void onEventChat(SocketIOClient client, AckRequest ackRequest, String dataStr) throws Exception {
        ImMessage data = null;
        try {
            dataStr = dataStr.replaceAll("\n", "");
            String jsonStr = encryptUtil.decrypt(dataStr, imSocketConfig.getChatSecretKey());
            data = JSONObject.parseObject(jsonStr, ImMessage.class);
        } catch (Exception e) {
            log.error("解密失败:{}", imSocketConfig.getChatSecretKey());
            log.error(e.getMessage(), e);
            ackRequest.sendAckData(R.data(-1, Kv.create().set("info", "解密失败"), "解密失败"));
            return;
        }
        if (data == null) {
            ackRequest.sendAckData(R.data(-1, Kv.create().set("info", "解密失败"), "解密失败"));
            return;
        }
        messageHandler.onEventChat(client, ackRequest, data);
    }

    @OnEvent(value = IMConstants.IM_EVENT_CHAT_FORWARD)
    public void onEventChatForward(SocketIOClient client, AckRequest ackRequest, String dataStr) throws Exception {
        dataStr = dataStr.replaceAll("\n", "");
        String jsonStr = encryptUtil.decrypt(dataStr, imSocketConfig.getChatSecretKey());
        MessageForward messageForward = JSONObject.parseObject(jsonStr, MessageForward.class);
        log.info("收到信息。。{}", messageForward);
        FriendEnum friendEnum = chatService.messageSendCheck(messageForward.getMessage());
        if (FriendEnum.NO_FRIEND == friendEnum) {
            log.info("已经不是好友，或不在群组，发送失败,fromId:{},userId:{}", messageForward.getMessage().getFromId(), messageForward.getMessage().getDestId());
            ackRequest.sendAckData(R.data(-1, Kv.create().set("info", "发送失败"), "发送失败"));
            return;
        }
        Long batchId = messageForward.getBatchId();
        List<MessageForward> list = FORWARD_MSG.get(batchId);
        if (list == null) {
            list = new ArrayList<>();
        }
        list.add(messageForward);
        FORWARD_MSG.put(batchId, list);
        if (list.size() == messageForward.getForwardSize()) {
            FORWARD_MSG.remove(batchId);
            list.sort((o1, o2) -> o2.getForwardIndex().compareTo(o1.getForwardIndex()));
            for (MessageForward forward : list) {
                messageHandler.onEventChatForward(ackRequest, forward.getMessage());
            }
        }
    }

    private static final Map<Long, List<MessageForward>> FORWARD_MSG = new ConcurrentHashMap<>();

}
