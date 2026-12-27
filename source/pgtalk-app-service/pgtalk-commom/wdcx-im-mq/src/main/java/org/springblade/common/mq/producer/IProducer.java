package org.springblade.common.mq.producer;

import org.springframework.amqp.rabbit.connection.CorrelationData;

/**
 * 生产者
 *
 * @author Tyd
 * @date 2020/07/06 19:29
 */
public interface IProducer {
    /**
     * 消息过期时间5分钟
     */
    long DEFAULT_TTL = 10 * 1000;

    /**
     * 发送
     *
     * @param data       数据
     * @param exchange   交换器
     * @param routingKey 路由键
     */
    void send(byte[] data, String exchange, String routingKey, CorrelationData correlationData);

}
