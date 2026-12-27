package org.springblade.live.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;

import java.io.IOException;

/**
 * @author Tyd
 * @date 2021/06/17 11:29
 */
@Slf4j
public abstract class AbstractVoiceConsumer<T> {

	@RabbitHandler
	public void process(String msg, Channel channel, Message message) throws IOException {
		try {
			T context = getContext(msg);
			boolean success = execute(context);
			if (success) {
				channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
				return;
			}
			requeue(channel, message);
		} catch (Exception e) {
			log.error(e.getMessage(), e);
			if (message.getMessageProperties().getRedelivered()) {
				reject(channel, message);
			} else {
				requeue(channel, message);
			}
		}
	}

	public abstract boolean execute(T context);

	public abstract T getContext (String msg);


	private void reject(Channel channel, Message message) throws IOException {
		log.error("消息已重复处理失败,拒绝再次接收...");
		channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
	}

	private void requeue(Channel channel, Message message) throws IOException {
		log.error("消息即将再次返回队列处理...");
		channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
	}
}
