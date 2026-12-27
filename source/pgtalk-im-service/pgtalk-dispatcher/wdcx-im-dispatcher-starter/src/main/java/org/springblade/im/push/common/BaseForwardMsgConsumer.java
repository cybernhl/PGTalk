package org.springblade.im.push.common;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

/**
 * @author Tyd
 * @date 2021/06/07 16:25
 */
@Slf4j
public abstract class BaseForwardMsgConsumer extends AbstractSyncConsumer<ForwardMessage> {

    @Autowired
    private MsgManager msgManager;

    @Override
    protected ForwardMessage getMessage(byte[] data) throws Exception {
        return SerializingUtil.deserialize(data, ForwardMessage.class);
    }

    @Override
    public boolean execute(ForwardMessage forwardMessage) throws Exception {
        if (log.isDebugEnabled()) {
            log.debug("{}消息:{}", getConsumerType(), forwardMessage);
        }
        long userId = forwardMessage.getClientUserId();
        ImMessage data = forwardMessage.getImMessage();
        if (msgManager.messageDeduplication(userId, data.getMsgId(), data.getMessageType(), Func.toJson(data))) {
            log.error("消息重复了 ：{}", data);
            return true;
        }
        return doExecute(forwardMessage);
    }

    protected abstract boolean doExecute (ForwardMessage forwardMessage) throws IOException, InterruptedException;
}
