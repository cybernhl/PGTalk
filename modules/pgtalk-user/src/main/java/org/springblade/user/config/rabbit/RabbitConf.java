package org.springblade.user.config.rabbit;

import org.springblade.common.mq.constant.RabbitConstant;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2021/06/15 10:43
 */
@Configuration
public class RabbitConf {

	/**
	 * 注册交换机
	 */
	@Bean
	public FanoutExchange exchangeRegister() {
		return ExchangeBuilder
			.fanoutExchange(RabbitConstant.EXCHANGE_REGISTER)
			.durable(true)
			.build();
	}

	/**
	 * 设置推荐人交换机
	 */
	@Bean
	public FanoutExchange exchangeRecommend() {
		return ExchangeBuilder
			.fanoutExchange(RabbitConstant.EXCHANGE_RECOMMEND)
			.durable(true)
			.build();
	}


}
