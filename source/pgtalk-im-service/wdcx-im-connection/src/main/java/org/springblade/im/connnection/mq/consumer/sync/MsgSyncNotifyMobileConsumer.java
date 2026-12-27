package org.springblade.im.connnection.mq.consumer.sync;

import lombok.extern.slf4j.Slf4j;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 设备同步确认通知消费者
 *
 * @author azx
 * @date 2020/12/08 17:35
 */

@Slf4j
@RabbitListener(queues = "#{queueSyncMsgNotifyMobile.name}", autoStartup = "false")
@Component
public class MsgSyncNotifyMobileConsumer extends AbstractMsgSyncNotifyConsumer {

    @Override
    public DeviceType getDeviceType() {
        return DeviceType.MOBILE;
    }
}
