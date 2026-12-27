package org.springblade.im.dispatcher.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.dispatcher.factory.SysMsgFactory;
import org.springblade.im.push.common.BaseForwardMsgConsumer;
import org.springblade.im.push.common.ConsumerTypeConstant;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 */
@Slf4j
@RabbitListener(queues = RabbitConstant.QUEUE_MSG_FROM_SYS)
@Component
public class SysMessageConsumer extends BaseForwardMsgConsumer {

    @Autowired
    private SysMsgFactory sysMsgFactory;

    @Override
    public boolean doExecute(ForwardMessage data) {
        this.processSysChat(data.getImMessage(), data.getClientUserId());
        return true;
    }

    @Override
    public String getConsumerType() {
        return ConsumerTypeConstant.SYSTEM_NOTICE.name();
    }

    private void processSysChat(ImMessage data, long toId) {
        sysMsgFactory.getSysMsgService(data.getMessageType()).messageProcessing(toId, data);
    }


}
