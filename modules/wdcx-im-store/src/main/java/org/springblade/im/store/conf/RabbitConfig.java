package org.springblade.im.store.conf;

import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 配置
 *
 * @author Tyd
 * @date 2020/07/23 18:37
 */
@Configuration
@EnableRabbit
public class RabbitConfig {

    /**
     * 消息存储MQ队列
     */
    @Bean
    public Queue queueMsgStore() {
        return QueueBuilder
                .durable(MqConstant.QUEUE_MSG_STORE)
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 消息存储MQ交换机
     */
    @Bean
    public Exchange exchangeMsgStore() {
        return ExchangeBuilder
                .directExchange(MqConstant.EXCHANGE_MSG_STORE)
                .durable(true)
                .build();
    }

    /**
     * 通过路由键绑定消息存储队列到交换机
     */
    @Bean
    public Binding bindingRoutingKeyMsgStore() {
        return BindingBuilder
                .bind(queueMsgStore())
                .to(exchangeMsgStore())
                .with(MqConstant.ROUTING_KEY_MSG_STORE)
                .noargs();
    }


    /**
     * 消息单聊存储MQ队列
     */
    @Bean
    public Queue queueMsgSingle() {
        return QueueBuilder
                .durable(MqConstant.QUEUE_MSG_SINGLE)
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 消息单聊存储MQ交换机
     */
    @Bean
    public Exchange exchangeMsgSingle() {
        return ExchangeBuilder
                .directExchange(MqConstant.EXCHANGE_MSG_SINGLE)
                .durable(true)
                .build();
    }

    /**
     * 通过路由键绑定消息单聊存储队列到交换机
     */
    @Bean
    public Binding bindingRoutingKeyMsgSingle() {
        return BindingBuilder
                .bind(queueMsgSingle())
                .to(exchangeMsgSingle())
                .with(MqConstant.ROUTING_KEY_MSG_SINGLE)
                .noargs();
    }

    /**
     * 消息已读存储MQ队列
     */
    @Bean
    public Queue queueMsgRead() {
        return QueueBuilder
                .durable(MqConstant.QUEUE_MSG_READ)
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 消息已读存储MQ交换机
     */
    @Bean
    public Exchange exchangeMsgRead() {
        return ExchangeBuilder
                .directExchange(MqConstant.EXCHANGE_MSG_READ)
                .durable(true)
                .build();
    }

    /**
     * 通过路由键绑定消息单聊已读队列到交换机
     */
    @Bean
    public Binding bindingRoutingKeyMsgRead() {
        return BindingBuilder
                .bind(queueMsgRead())
                .to(exchangeMsgRead())
                .with(MqConstant.ROUTING_KEY_MSG_READ)
                .noargs();
    }

}
