package org.springblade.im.connnection.event.handler;

import com.corundumstudio.socketio.AckRequest;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.connnection.service.chat.ChatService;
import org.springblade.im.connnection.service.chat.ClientConnectService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author Tyd
 * @date 2020/08/03 9:28
 */
@Component
@Slf4j
public class HeatbeatHandler {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ClientMapService clientService;

    @Autowired
    private ClientConnectService connectService;

    /**
     * 客户端事件
     *
     * @param client     　客户端信息
     * @param ackRequest 请求信息
     * @param data       　客户端发送数据
     */
    public void onEventHeart(SocketIOClient client, AckRequest ackRequest, ImMessage data) {
        ackRequest.sendAckData(R.data(1, Kv.create().set("info", data.getMsgId()), "success"));
        log.debug("客户端ip地址：{}", client.getRemoteAddress());
        // 如果是新连接，则放入session list
        DeviceType deviceType = clientService.getDeviceType(data.getDevType());
        SocketIOClient oldClient = ClientMapService.clientMap.get(data.getFromId(), deviceType);
        if (Objects.isNull(oldClient)) {
            log.info("新的心跳连接被加入：{}，设备类型={}", data.getFromId(), data.getDevType());
            connectService.updateOnline(data.getFromId(), data.getDevType(), client.getSessionId() + "");
            chatService.sendOnlineNotice(data.getFromId(), data.getDevType());
            clientService.addClient(data.getFromId(), data.getDevType(), client);
        } else if (!oldClient.getSessionId().equals(client.getSessionId())) {
            log.debug("新设备: {}, 旧设备:{}", client.getSessionId(), oldClient.getSessionId());
            oldClient.disconnect();
            log.info("新的心跳连接被加入：{}，设备类型={}", data.getFromId(), data.getDevType());
            connectService.updateOnline(data.getFromId(), data.getDevType(), client.getSessionId() + "");
            chatService.sendOnlineNotice(data.getFromId(), data.getDevType());
            clientService.addClient(data.getFromId(), data.getDevType(), client);
        }
    }
}
