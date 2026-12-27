package org.springblade.live.config.rabbit;

import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author azx
 */
@Configuration
public class RabbitConf {

	/**
	 * 注册交换机
	 */
	@Bean
	public FanoutExchange exchange() {
		return ExchangeBuilder
			.fanoutExchange(RabbitConstant.EXCHANGE_REGISTER)
			.durable(true)
			.build();
	}

	/**
	 * 声聊队列
	 */
	@Bean
	public Queue queueVoiceCreateUser() {
		return QueueBuilder
			.durable(RabbitConstant.QUEUE_VOICE_CREATE_USER)
			.build();
	}

	/**
	 * 声聊绑定
	 */
	@Bean
	public Binding bindingRegisterVoice() {
		return BindingBuilder
			.bind(queueVoiceCreateUser())
			.to(exchange());
	}
}
