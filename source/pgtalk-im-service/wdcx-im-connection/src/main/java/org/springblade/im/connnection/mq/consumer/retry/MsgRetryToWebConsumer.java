package org.springblade.im.connnection.mq.consumer.retry;


import org.springblade.im.common.tool.consant.DeviceType;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 消息重试
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Component
@RabbitListener(queues = "#{queueMsgWebRetry.name}", autoStartup = "false")
public class MsgRetryToWebConsumer extends AbstractMsgRetryConsumer {

    @Override
    public DeviceType getDeviceType() {
        return DeviceType.WEB;
    }
}
