package org.springblade.im.push.conf;

import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/07/23 19:04
 */
@Configuration
public class RabbitConfig {

    /**
     * 消息推送MQ队列
     */
    @Bean
    public Queue queueNotice() {
        return QueueBuilder
                .nonDurable(MqConstant.QUEUE_NOTICE)
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 消息推送MQ交换机
     */
    @Bean
    public Exchange exchangeNotice() {
        return ExchangeBuilder
                .directExchange(MqConstant.EXCHANGE_NOTICE)
                .durable(false)
                .build();
    }

    /**
     * 通过路由键绑定消息推送队列到交换机
     */
    @Bean
    public Binding bindingRoutingKeyNotice() {
        return BindingBuilder
                .bind(queueNotice())
                .to(exchangeNotice())
                .with(MqConstant.ROUTING_KEY_NOTICE)
                .noargs();
    }
}
