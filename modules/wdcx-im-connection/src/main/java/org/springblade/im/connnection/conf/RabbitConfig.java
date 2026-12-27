package org.springblade.im.connnection.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.template.DeadLetterTemplate;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/06/30 17:26
 */
@EnableRabbit
@Configuration
@Slf4j
public class RabbitConfig {

    @Autowired
    private ImSocketConfig socketConfig;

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
                .bind(queueMsgStore())
                .to(exchangeMsgStore())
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
                .bind(queueMsgStore())
                .to(exchangeMsgStore())
                .with(MqConstant.ROUTING_KEY_MSG_READ)
                .noargs();
    }

    /**
     * 转发业务服消息到APP客户端队列
     */
    @Bean
    public Queue queueMsgToClient() {
        return QueueBuilder
                .nonDurable(MqConstant.PREFIX_QUEUE_MSG_TO_CLIENT + socketConfig.getNodeData())
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 转发业务服消息到APP客户端交换机
     */
    @Bean
    public Exchange exchangeMsgToClient() {
        return ExchangeBuilder
                .directExchange(MqConstant.PREFIX_EXCHANGE_MSG_TO_CLIENT + socketConfig.getNodeData())
                .durable(false)
                .build();
    }

    /**
     * 绑定转发业务服消息到APP客户端
     */
    @Bean
    public Binding bindingRoutingKeyMsgToClient() {
        return BindingBuilder
                .bind(queueMsgToClient())
                .to(exchangeMsgToClient())
                .with(MqConstant.PREFIX_ROUTING_KEY_MSG_TO_CLIENT + socketConfig.getNodeData())
                .noargs();
    }

    /**
     * 转发业务服消息到Web客户端队列
     */
    @Bean
    public Queue queueMsgToWeb() {
        return QueueBuilder
                .nonDurable(MqConstant.PREFIX_QUEUE_MSG_TO_WEB + socketConfig.getNodeData())
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 转发业务服消息到APP客户端交换机
     */
    @Bean
    public Exchange exchangeMsgToWeb() {
        return ExchangeBuilder
                .directExchange(MqConstant.PREFIX_EXCHANGE_MSG_TO_WEB + socketConfig.getNodeData())
                .durable(false)
                .build();
    }

    /**
     * 绑定转发业务服消息到APP客户端
     */
    @Bean
    public Binding bindingRoutingKeyMsgToWeb() {
        return BindingBuilder
                .bind(queueMsgToWeb())
                .to(exchangeMsgToWeb())
                .with(MqConstant.PREFIX_ROUTING_KEY_MSG_TO_WEB + socketConfig.getNodeData())
                .noargs();
    }

    /**
     * 死信队列
     */
    @Bean
    public Queue defaultDeadLetterQueue() {
        return QueueBuilder
                .nonDurable(MqConstant.DEFAULT_DEAD_LETTER_QUEUE)
                .build();
    }

    /**
     * 死信交换机
     */
    @Bean
    public Exchange defaultDeadLetterExchange() {
        return ExchangeBuilder
                .directExchange(MqConstant.DEFAULT_DEAD_LETTER_EXCHANGE)
                .durable(false)
                .build();
    }

    /**
     * 死信routing_key绑定
     */
    @Bean
    public Binding bindingDefaultDeadLetterRoutingKey() {
        return BindingBuilder
                .bind(defaultDeadLetterQueue())
                .to(defaultDeadLetterExchange())
                .with(MqConstant.DEFAULT_DEAD_LETTER_ROUTING_KEY)
                .noargs();
    }

    /**
     * 消息重试队列
     */
    @Bean
    public Queue queueMsgRetry() {
        // 设置超时队列
        return QueueBuilder.nonDurable(MqConstant.QUEUE_MSG_RETRY + socketConfig.getNodeData())
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 消息重试交换机
     */
    @Bean
    public Exchange exchangeMsgRetry() {
        return new ExchangeBuilder(MqConstant.EXCHANGE_MSG_RETRY + socketConfig.getNodeData(), "x-delayed-message")
                .durable(false)
                .withArgument("x-delayed-type", "direct")
                .build();
    }

    /**
     * 消息重试routing_key绑定
     */
    @Bean
    public Binding bindingRoutingKeyMsgRetry() {
        return BindingBuilder
                .bind(queueMsgRetry())
                .to(exchangeMsgRetry())
                .with(MqConstant.ROUTING_KEY_MSG_RETRY + socketConfig.getNodeData())
                .noargs();
    }

    /**
     * 消息重试队列
     */
    @Bean
    public Queue queueMsgWebRetry() {
        // 设置超时队列
        return QueueBuilder.nonDurable(MqConstant.QUEUE_MSG_RETRY_WEB + socketConfig.getNodeData())
                .withArguments(DeadLetterTemplate.defaultDeadLetterQueue())
                .build();
    }

    /**
     * 消息重试交换机
     */
    @Bean
    public Exchange exchangeMsgWebRetry() {
        return new ExchangeBuilder(MqConstant.EXCHANGE_MSG_RETRY_WEB + socketConfig.getNodeData(), "x-delayed-message")
                .durable(false)
                .withArgument("x-delayed-type", "direct")
                .build();
    }

    /**
     * 消息重试routing_key绑定
     */
    @Bean
    public Binding bindingRoutingKeyWebMsgRetry() {
        return BindingBuilder
                .bind(queueMsgWebRetry())
                .to(exchangeMsgWebRetry())
                .with(MqConstant.ROUTING_KEY_MSG_RETRY_WEB + socketConfig.getNodeData())
                .noargs();
    }

    /**
     * 设备同步消息队列(Server-Client)
     */
    @Bean
    public Queue queueSyncMsgNotifyMobile() {
        return QueueBuilder
                .nonDurable(MqConstant.PREFIX_QUEUE_SYNC_MSG_NOTIFY_MOBILE + socketConfig.getNodeData())
                .build();
    }

    /**
     * 设备同步消息交换机(Server-Client)
     */
    @Bean
    public Exchange exchangeSyncMsgNotifyMobile() {
        return ExchangeBuilder
                .directExchange(MqConstant.PREFIX_EXCHANGE_SYNC_MSG_NOTIFY_MOBILE + socketConfig.getNodeData())
                .durable(false)
                .build();
    }

    /**
     * 绑定设备同步消息(Server-Client)
     */
    @Bean
    public Binding bindingRoutingKeyMsgNotifyMobile() {
        return BindingBuilder
                .bind(queueSyncMsgNotifyMobile())
                .to(exchangeSyncMsgNotifyMobile())
                .with(MqConstant.PREFIX_ROUTING_KEY_SYNC_MSG_NOTIFY_MOBILE + socketConfig.getNodeData())
                .noargs();
    }

    /**
     * 设备同步消息队列(Server-Client)
     */
    @Bean
    public Queue queueSyncMsgNotifyWeb() {
        return QueueBuilder
                .nonDurable(MqConstant.PREFIX_QUEUE_SYNC_MSG_NOTIFY_WEB + socketConfig.getNodeData())
                .build();
    }

    /**
     * 设备同步消息交换机(Server-Client)
     */
    @Bean
    public Exchange exchangeSyncMsgNotifyWeb() {
        return ExchangeBuilder
                .directExchange(MqConstant.PREFIX_EXCHANGE_SYNC_MSG_NOTIFY_WEB + socketConfig.getNodeData())
                .durable(false)
                .build();
    }

    /**
     * 绑定设备同步消息(Server-Client)
     */
    @Bean
    public Binding bindingRoutingKeyMsgNotifyWeb() {
        return BindingBuilder
                .bind(queueSyncMsgNotifyWeb())
                .to(exchangeSyncMsgNotifyWeb())
                .with(MqConstant.PREFIX_ROUTING_KEY_SYNC_MSG_NOTIFY_WEB + socketConfig.getNodeData())
                .noargs();
    }


    /**
     * 设备间同步消息确认客户端队列(Client-Server)
     */
    @Bean
    public Queue syncConfirmFromClientQueue() {
        return QueueBuilder
                .nonDurable(MqConstant.QUEUE_SYNC_MSG_CONFIRM_FROM_CLIENT)
                .build();
    }

    /**
     * 设备间同步消息确认客户端交换机(Client-Server)
     */
    @Bean
    public Exchange syncConfirmFromClientExchange() {
        return ExchangeBuilder
                .directExchange(MqConstant.EXCHANGE_SYNC_MSG_CONFIRM_FROM_CLIENT)
                .durable(false)
                .build();
    }

    /**
     * 绑定设备间同步消息确认客户端路由和交换(Client-Server)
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
