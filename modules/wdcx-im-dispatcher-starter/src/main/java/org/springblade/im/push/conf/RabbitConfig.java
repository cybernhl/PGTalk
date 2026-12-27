package org.springblade.im.push.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 消息队列
 *
 * @author Tyd
 * @date 2020/07/09 15:03
 */
@Configuration
@Slf4j
public class RabbitConfig {

    @Bean
    public RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory) {
        connectionFactory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        connectionFactory.setPublisherReturns(true);
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            log.debug("消息发送成功:correlationData({}),ack({}),cause({})", correlationData, ack, cause);
        });
        rabbitTemplate.setReturnCallback((message, replyCode, replyText, exchange, routingKey) ->
                log.error("消息丢失:exchange({}),route({}),replyCode({}),replyText({}),message({})", exchange, routingKey, replyCode, replyText, message)
        );
        return rabbitTemplate;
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

    /**
     * 设备间同步消息确认队列
     */
    @Bean
    public Queue syncConfirmFromClientQueue() {
        return QueueBuilder
                .nonDurable(MqConstant.QUEUE_SYNC_MSG_CONFIRM_FROM_CLIENT)
                .build();
    }

    /**
     * 设备间同步消息确认交换机
     */
    @Bean
    public Exchange syncConfirmFromClientExchange() {
        return ExchangeBuilder
                .directExchange(MqConstant.EXCHANGE_SYNC_MSG_CONFIRM_FROM_CLIENT)
                .durable(false)
                .build();
    }

    /**
     * 绑定设备间同步消息确认路由和交换
     */
    @Bean
    public Binding bindingSyncConfirmFromClient() {
        return BindingBuilder
                .bind(syncConfirmFromClientQueue())
                .to(syncConfirmFromClientExchange())
                .with(MqConstant.ROUTING_KEY_SYNC_MSG_CONFIRM_FROM_CLIENT)
                .noargs();
    }
}


