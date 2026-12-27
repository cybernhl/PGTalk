package org.springblade.common.config.rabbit.queue;

import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2021/06/18 11:02
 */
@Configuration
public class VoiceQueue {

	/**
	 * 消息存储MQ队列
	 */
	@Bean
	public Queue queueMsgFromVoiceChat() {
		return QueueBuilder
			.nonDurable(RabbitConstant.QUEUE_MSG_FROM_VOICE_CHAT)
			.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
			.build();
	}

	/**
	 * 消息存储MQ交换机
	 */
	@Bean
	public Exchange exchangeFromVoiceChat() {
		return ExchangeBuilder
			.directExchange(RabbitConstant.EXCHANGE_MSG_FROM_VOICE_CHAT)
			.durable(false)
			.build();
	}

	/**
	 * 通过路由键绑定消息存储队列到交换机
	 */
	@Bean
	public Binding bindingRoutingKeyFromVoiceChat() {
		return BindingBuilder
			.bind(queueMsgFromVoiceChat())
			.to(exchangeFromVoiceChat())
			.with(RabbitConstant.ROUTING_KEY_MSG_FROM_VOICE_CHAT)
			.noargs();
	}
}
