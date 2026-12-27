package org.springblade.im.dispatcher.conf;

import org.springblade.common.mq.constant.MqConstant;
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
public class SysQueue {

	/**
	 * 消息存储MQ队列
	 */
	@Bean
	public Queue queueMsgFromSys() {
		return QueueBuilder
			.nonDurable(RabbitConstant.QUEUE_MSG_FROM_SYS)
			.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
			.build();
	}

	/**
	 * 消息存储MQ交换机
	 */
	@Bean
	public Exchange exchangeFromSys() {
		return ExchangeBuilder
			.directExchange(RabbitConstant.EXCHANGE_MSG_FROM_SYS)
			.durable(false)
			.build();
	}

	/**
	 * 通过路由键绑定消息存储队列到交换机
	 */
	@Bean
	public Binding bindingRoutingKeyFromSys() {
		return BindingBuilder
			.bind(queueMsgFromSys())
			.to(exchangeFromSys())
			.with(RabbitConstant.ROUTING_KEY_MSG_FROM_SYS)
			.noargs();
	}


	/**
	 * 上线队列
	 */
	@Bean
	public Queue onlineMsgQueue() {
		return QueueBuilder
				.nonDurable(MqConstant.QUEUE_ONLINE_MSG)
				.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
				.build();
	}

	/**
	 * 上线交换机
	 */
	@Bean
	public Exchange onlineMsgExchange() {
		return ExchangeBuilder
				.directExchange(MqConstant.EXCHANGE_ONLINE_MSG)
				.durable(false)
				.build();
	}

	/**
	 * 绑定上下路由和交换
	 */
	@Bean
	public Binding bindingOnlineMsg() {
		return BindingBuilder
				.bind(onlineMsgQueue())
				.to(onlineMsgExchange())
				.with(MqConstant.ROUTING_KEY_ONLINE_MSG)
				.noargs();
	}

	/**
	 * 下线队列
	 */
	@Bean
	public Queue offlineMsgQueue() {
		return QueueBuilder
				.nonDurable(MqConstant.QUEUE_OFFLINE_MSG)
				.withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
				.build();
	}

	/**
	 * 下线交换机
	 */
	@Bean
	public Exchange offlineMsgExchange() {
		return ExchangeBuilder
				.directExchange(MqConstant.EXCHANGE_OFFLINE_MSG)
				.durable(false)
				.build();
	}

	/**
	 * 绑定下线交换机和路由
	 */
	@Bean
	public Binding bindingOfflineMsg() {
		return BindingBuilder
				.bind(offlineMsgQueue())
				.to(offlineMsgExchange())
				.with(MqConstant.ROUTING_KEY_OFFLINE_MSG)
				.noargs();
	}
}
