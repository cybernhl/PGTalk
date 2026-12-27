package org.springblade.im.dispatcher.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.common.mq.entity.OnOffLineMessage;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 离线
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Component
@Slf4j
@RabbitListener(queues = MqConstant.QUEUE_OFFLINE_MSG)
public class OfflineMsgConsumer extends AbstractSyncConsumer<OnOffLineMessage> {

    @Autowired
    private MsgCounterService msgCounterService;

    @Override
    public boolean execute(OnOffLineMessage msg) {
        try {
            if (log.isDebugEnabled()) {
                log.info("下线通知,{}", msg);
            }
            msgCounterService.sendOfflineNotice(msg.getUserId(), msg.getDevice());
            return true;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return false;
        }
    }

    @Override
    protected OnOffLineMessage getMessage(byte[] data) throws Exception {
		return SerializingUtil.deserialize(data, OnOffLineMessage.class);
    }

    @Override
    public String getConsumerType() {
        return "离线通知消费者";
    }
}
