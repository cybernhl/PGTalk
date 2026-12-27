package org.springblade.feed.config;

import org.springblade.common.mq.constant.RabbitConstant;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2021/06/15 20:02
 */
@Configuration
public class RabbitConf {

	/**
	 * 朋友圈追踪
	 */
	@Bean
	public FanoutExchange feedSubscribeExchange() {
		return ExchangeBuilder
			.fanoutExchange(RabbitConstant.EXCHANGE_FEED_SUBSCRIBE)
			.durable(true)
			.build();
	}

	/**
	 * 发朋友圈
	 */
	@Bean
	public FanoutExchange postFeedExchange() {
		return ExchangeBuilder
			.fanoutExchange(RabbitConstant.EXCHANGE_POST_FEED)
			.durable(true)
			.build();
	}
}
