package org.springblade.common.mq;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;

import java.io.IOException;

/**
 * @author Tyd
 * @date 2021/06/15 16:11
 */
@Slf4j
public abstract class AbstractBizConsumer<T> {

	@RabbitHandler
	public void process(String msg, Channel channel, Message message) throws IOException {
		try {
			log.debug("消费者接收到{}: {}", getConsumerType(), msg);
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

	protected void confirm(Channel channel, Message message, String msg) throws IOException {
		log.debug("消费者消息已确认【{}】: 【{}】", getConsumerType(), msg);
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}

	protected void reject(Channel channel, Message message, String msg) throws IOException {
		log.error("【{}】消费者消息处理失败: 【{}】", getConsumerType(), msg);
		channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
	}

	protected void requeue(Channel channel, Message message, String msg) throws IOException {
		log.error("【{}】消费者即将再次返回【{}】到队列处理: 【{}】", getConsumerType(), msg);
		channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
	}
}
