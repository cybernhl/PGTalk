package org.springblade.common.config.rabbit;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.config.rabbit.queue.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author Tyd
 * @date 2020/11/28 11:47
 */
@Configuration
@Slf4j
@Import({
	P2pQueue.class, GroupQueue.class, SysQueue.class, LiveQueue.class, VoiceQueue.class
})
public class RabbitConfig {

	@Bean
	public RabbitAdmin rabbitAdmin(CachingConnectionFactory connectionFactory) {
		return new RabbitAdmin(connectionFactory);
	}

	@Bean
	public RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory) {
		connectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
		connectionFactory.setPublisherReturns(true);
		RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
		rabbitTemplate.setMandatory(true);
		rabbitTemplate.setConfirmCallback((correlationData, ack, cause) ->
			log.info("消息发送成功:correlationData({}),ack({}),cause({})", correlationData, ack, cause)
		);
		rabbitTemplate.setReturnCallback((message, replyCode, replyText, exchange, routingKey) ->
			log.error("消息丢失:exchange({}),route({}),replyCode({}),replyText({}),message({})", exchange, routingKey, replyCode, replyText, message)

		);
		return rabbitTemplate;
	}
}
