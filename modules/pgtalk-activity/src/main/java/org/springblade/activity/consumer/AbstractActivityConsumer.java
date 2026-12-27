package org.springblade.activity.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.time.Duration;

/**
 * @author Tyd
 * @date 2021/06/15 16:11
 */
@Slf4j
public abstract class AbstractActivityConsumer<T> {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@RabbitHandler
	public void process(String msg, Channel channel, Message message) throws IOException {
		try {
			log.info("{}消费者接收到{}: {}", getActivityType(), getConsumerType(), msg);
			if (getAndSetIsDuplication(message)) {
				log.info("消息重复：{}", message);
				confirm(channel, message, msg);
				return;
			}
			T context = getContext(msg);
			boolean success = execute(context);
			if (success) {
				confirm(channel, message, msg);
				return;
			}
			reject(channel, message, msg);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			if (message.getMessageProperties().getRedelivered()) {
				reject(channel, message, msg);
			} else {
				requeue(channel, message, msg);
			}
		}
	}

	public abstract boolean execute(T context);

	public abstract T getContext(String msg);

	public abstract String getConsumerType();

	public abstract String getActivityType();


	protected void confirm(Channel channel, Message message, String msg) throws IOException {
		log.info("【{}】消费者消息已确认【{}】: 【{}】", getActivityType(), getConsumerType(), msg);
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}

	protected void reject(Channel channel, Message message, String msg) throws IOException {
		log.error("【{}】消费者消息已重复处理失败,拒绝再次接收【{}】: 【{}】", getActivityType(), getConsumerType(), msg);
		channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
	}

	protected void requeue(Channel channel, Message message, String msg) throws IOException {
		log.error("【{}】消费者即将再次返回【{}】到队列处理: 【{}】", getActivityType(), getConsumerType(), msg);
		channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
	}

	private String getDuplicateKey(String messageId) {
		return "Activity:" + getConsumerType() + ":" + getActivityType() + ":" + messageId;
	}

	/**
	 * 消息去重
	 * @param message 消息体
	 * @return 是否重复
	 */
	private boolean getAndSetIsDuplication(Message message) {
		String messageId = message.getMessageProperties().getMessageId();
		boolean duplication = StringUtils.isNoneBlank(messageId);
		if (duplication) {
			return true;
		}
		bladeStringRedis.setEx(getDuplicateKey(messageId), "1", Duration.ofSeconds(60));
		return false;
	}
}
