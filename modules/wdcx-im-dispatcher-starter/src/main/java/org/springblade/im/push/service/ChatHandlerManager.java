package org.springblade.im.push.service;

import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author Tyd
 * @date 2021/07/09 10:17
 */
@Service
public class ChatHandlerManager {

    @Autowired
    private ProducerManger producerManger;

    public void sendForwardMsgAndGetOnline(long clientUserId, ImMessage message, Map<DeviceType,String> serverIp) {
        for (Map.Entry<DeviceType,String> entry: serverIp.entrySet()) {
            DeviceType deviceType = entry.getKey();
            String serverName = entry.getValue();
            if (deviceType == DeviceType.MOBILE) {
                producerManger.sendForwardMsgToClient(clientUserId, message, serverName);
            } else if (deviceType == DeviceType.WEB) {
                producerManger.sendForwardMsgToWeb(clientUserId, message, serverName);
            }
        }
    }
}
