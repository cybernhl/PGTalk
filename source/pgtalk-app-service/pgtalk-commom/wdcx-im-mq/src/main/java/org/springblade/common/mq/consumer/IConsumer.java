package org.springblade.common.mq.consumer;

import com.rabbitmq.client.Channel;

import java.util.Map;

/**
 * 消费者
 *
 * @author Tyd
 * @date 2020/07/14 10:15
 */
public interface IConsumer {

    String getConsumerType();

    void process(byte[] data, Map<String, Object> headers, Channel channel) throws Exception;
}
