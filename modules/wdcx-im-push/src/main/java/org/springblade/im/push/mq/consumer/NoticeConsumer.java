package org.springblade.im.push.mq.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.common.mq.entity.NoticeMessage;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springblade.im.push.service.notice.NoticeService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 推送消息消费者
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Component
@Slf4j
@RabbitListener(queues = {MqConstant.QUEUE_NOTICE}, concurrency = "10-50")
public class NoticeConsumer extends AbstractSyncConsumer<NoticeMessage> {

	@Autowired
	private NoticeService noticeService;

	@Override
	public boolean execute(NoticeMessage msg) {
		long startTime = System.currentTimeMillis();
		noticeService.pushUserMessage(msg.getUserId(), msg.getImMessage(), msg.getCustom(), msg.getDevice());
		log.info("執行推送耗時====={}", System.currentTimeMillis() - startTime);
		return true;
	}

	@Override
	protected NoticeMessage getMessage(byte[] data) throws Exception {
		return SerializingUtil.deserialize(data, NoticeMessage.class);
	}

	@Override
	public String getConsumerType() {
		return "推送消息消费者";
	}
}
