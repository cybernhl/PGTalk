package org.springblade.im.connnection.event.handler;

import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.service.chat.ChatService;
import org.springblade.im.connnection.service.chat.ClientConnectService;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/08/03 9:28
 */
@Component
@Slf4j
public class DisconnectHandler {

    @Autowired
    private ClientMapService clientService;

    @Autowired
    private ClientConnectService connectService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private ImSocketConfig socketConfig;

    /**
     * 客户端关闭连接时触发
     *
     * @param client
     */
    public void onDisconnect(SocketIOClient client) {
        String now = new DateTime().toString("yyyy-MM-dd HH:mm:ss");
        long userId = clientService.getUserId(client);
        log.info("客户端关闭连接时触发下线：{},userId={},client={}", now, userId, client.getSessionId());
        if (userId > 0) {
            int device = clientService.getDeviceId(client);

            String localAddress = socketConfig.getLocal() + "_" +socketConfig.getSocket();

            String userIp = clientService.getUserIp(userId, device);

            if (StringUtils.isNotBlank(userIp) && localAddress.equals(userIp)) {
                // 移除连接ip
                clientService.removeRedisUserIp(userId, device);
                // 刷新离线状态
                connectService.deleteOnline(userId, device, true);
                // 推送好友离线通知
                chatService.sendOfflineNotice(userId, device);
            } else {
                // 若是连接ip已空说明用户已离线
                // 若是不为空则可能在其他机器, 无需刷新状态
                boolean isOffline = StringUtils.isBlank(userIp);
                if (isOffline) {
                    connectService.deleteOnline(userId, device, true);
                    // 推送好友离线通知
                    chatService.sendOfflineNotice(userId, device);
                }
            }
            log.info("下线时间：{},userId={},device={}", now, userId, device);
            clientService.removeClient(userId,device);
        }
        client.disconnect();
    }
}
