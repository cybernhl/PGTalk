package org.springblade.im.connnection.mq.consumer.chat;

import lombok.extern.slf4j.Slf4j;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author azx
 * @date 2020/12/03 13:01
 */
@Slf4j
@RabbitListener(queues = "#{queueMsgToClient.name}", autoStartup = "false")
@Component
public class MsgToMobileConsumer extends AbstractMsgConsumer {

    @Override
    public DeviceType getDeviceType() {
        return DeviceType.MOBILE;
    }
}
