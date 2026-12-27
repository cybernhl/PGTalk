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
public class LiveQueue {

	/**
	 * 消息存储MQ队列
	 */
	@Bean
	public Queue queueMsgFromLive() {
		return QueueBuilder
			.nonDurable(RabbitConstant.QUEUE_MSG_FROM_LIVE)
			.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
			.build();
	}

	/**
	 * 消息存储MQ交换机
	 */
	@Bean
	public Exchange exchangeFromLive() {
		return ExchangeBuilder
			.directExchange(RabbitConstant.EXCHANGE_MSG_FROM_LIVE)
			.durable(false)
			.build();
	}

	/**
	 * 通过路由键绑定消息存储队列到交换机
	 */
	@Bean
	public Binding bindingRoutingKeyFromLive() {
		return BindingBuilder
			.bind(queueMsgFromLive())
			.to(exchangeFromLive())
			.with(RabbitConstant.ROUTING_KEY_MSG_FROM_LIVE)
			.noargs();
	}
}
