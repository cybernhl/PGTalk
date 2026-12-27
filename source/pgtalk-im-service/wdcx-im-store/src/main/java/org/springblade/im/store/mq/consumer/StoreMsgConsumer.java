package org.springblade.im.store.mq.consumer;

import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.store.service.message.IMessageService;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息持久化消费者
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Component
@Slf4j
@RabbitListener(queues = MqConstant.QUEUE_MSG_STORE)
public class StoreMsgConsumer extends AbstractSyncConsumer<ImMessage> {

	@Autowired
	private IMessageService messageService;

	@Override
	public boolean execute(ImMessage msg) {
		long now = System.currentTimeMillis();
		log.info("开始处理存储消息：存储数量：{}", msg);
		boolean flag = true;
		if (msg.getFromType() == IMConstants.MSG_FROM_VOICE) {
			flag = messageService.saveVoiceMessage(msg);
			return flag;
		}
		if (MessageUtils.messageSaveType(msg.getMessageType()) && MessageUtils.saveOfflineMessageType(msg.getMessageType())) {
			flag =  messageService.saveCloudMessage(msg);
		}
		if (msg.getMessageType() == IMConstants.MSG_TYPE_REBACK) {
			flag = messageService.withdrawCloudMessage(msg);
		}
		log.info("消息存储耗时：{}", System.currentTimeMillis() - now);
		return flag;
	}

	@Override
	protected ImMessage getMessage(byte[] data) throws Exception {
		ImMessage msg = SerializingUtil.deserialize(data,ImMessage.class);
		return msg;
	}

	@Override
	public String getConsumerType() {
		return "消息持久化消费者";
	}

}
