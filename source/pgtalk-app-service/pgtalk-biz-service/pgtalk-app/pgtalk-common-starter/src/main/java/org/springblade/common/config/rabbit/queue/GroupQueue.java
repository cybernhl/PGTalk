package org.springblade.common.config.rabbit.queue;

import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 群组
 * @author Tyd
 * @date 2021/06/18 11:02
 */
@Configuration
public class GroupQueue {

	@Bean
	public Queue queueMsgFromGroup() {
		return QueueBuilder
			.nonDurable(RabbitConstant.QUEUE_MSG_FROM_GROUP)
			.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
			.build();
	}

	@Bean
	public Exchange exchangeFromGroup() {
		return ExchangeBuilder
			.directExchange(RabbitConstant.EXCHANGE_MSG_FROM_GROUP)
			.durable(false)
			.build();
	}

	@Bean
	public Binding bindingRoutingKeyFromGroup() {
		return BindingBuilder
			.bind(queueMsgFromGroup())
			.to(exchangeFromGroup())
			.with(RabbitConstant.ROUTING_KEY_MSG_FROM_GROUP)
			.noargs();
	}
}
