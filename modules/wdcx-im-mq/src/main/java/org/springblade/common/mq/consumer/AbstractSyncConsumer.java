package org.springblade.common.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.messaging.handler.annotation.Headers;
import org.springframework.messaging.handler.annotation.Payload;

import java.util.Map;

/**
 * 同步消费类
 *
 * @author Tyd
 * @date 2020/07/17 11:46
 */

@Slf4j
public abstract class AbstractSyncConsumer<T> extends AbstractConsumer<T> {

    @RabbitHandler
    @Override
    public void process(@Payload byte[] data, @Headers Map<String, Object> headers, Channel channel) {
        handleAck(data, headers, channel);
    }
}
