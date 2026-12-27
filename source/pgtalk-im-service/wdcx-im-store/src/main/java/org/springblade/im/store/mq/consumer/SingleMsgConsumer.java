package org.springblade.im.store.mq.consumer;


import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.im.store.service.message.IMessageService;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 个人消息存储
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Component
@Slf4j
@RabbitListener(queues = MqConstant.QUEUE_MSG_SINGLE)
public class SingleMsgConsumer extends AbstractSyncConsumer<ForwardMessage> {

	@Autowired
	private IMessageService messageService;

	@Override
	public boolean execute(ForwardMessage data) throws Exception {
		if (log.isDebugEnabled()) {
			log.debug("个人消息:{}", data);
		}
		if (data == null) {
			return true;
		}
		if (data.getClientUserId() == 0) {
			log.error("用户ID为空");
			return true;
		}
		boolean flag = messageService.saveCloudSingleMessage(data.getImMessage(), data.getClientUserId());
		log.info("单聊消息处理状态====" + flag);
		return true;
	}

	@Override
	protected ForwardMessage getMessage(byte[] data) throws Exception {
		return SerializingUtil.deserialize(data, ForwardMessage.class);
	}

	@Override
	public String getConsumerType() {
		return "个人消息存储";
	}
}
