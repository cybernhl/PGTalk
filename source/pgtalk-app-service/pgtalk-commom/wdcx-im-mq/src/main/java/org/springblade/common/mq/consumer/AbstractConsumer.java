package org.springblade.common.mq.consumer;

import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.Action;
import org.springframework.amqp.support.AmqpHeaders;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 抽象消费类
 *
 * @author Tyd
 * @date 2020/07/17 15:08
 */
@Slf4j
public abstract class AbstractConsumer<T> implements IConsumer {

    public void handleAck(byte[] bytes, Map<String, Object> headers, Channel channel) {

        long now = System.currentTimeMillis();
        Long deliveryTag = (Long) headers.get(AmqpHeaders.DELIVERY_TAG);
        Action action = Action.ACCEPT;
        T data = null;
        try {
            data = getMessage(bytes);
            boolean success = execute(data);
            if (!success) {
                action = Action.RETRY;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            action = Action.REJECT;
        } finally {
            try {
                if (action == Action.ACCEPT) {
                    channel.basicAck(deliveryTag, false);
                    if (log.isDebugEnabled()) {
                        log.debug("消息已经确认:{}", data);
                    }

                } else if (action == Action.REJECT) {
                    channel.basicReject(deliveryTag, false);
                    log.warn("消息已经拒绝：{}", data);
                } else {
                    if (retryCountData.containsKey(deliveryTag)) {
                        int tryCount = retryCountData.get(deliveryTag);
                        if (tryCount >= 3) {
                            log.warn("消息重试次数大于最大次数：{}", data);
                            channel.basicReject(deliveryTag, false);
                        } else {
                            log.warn("消息重试，{}", data);
                            retryCountData.put(deliveryTag, retryCountData.get(deliveryTag) + 1);
                        }
                    } else {
                        log.warn("消息重试，{}", data);
                        retryCountData.put(deliveryTag, 1);
                        channel.basicNack(deliveryTag, false, true);
                    }
                }
                long endTime = System.currentTimeMillis();
                log.info("消息{}处理耗时：{}", data, (endTime - now));
            } catch (IOException ex) {
                log.error(ex.getMessage(), ex);
				long endTime = System.currentTimeMillis();
				log.info("消息{}异常处理耗时：{}", data, (endTime - now));
            }
        }
    }

    /**
     * 执行异步队列
     *
     * @param data 消息
     * @return 业务是否成功
     * @throws Exception 异常
     */
    public abstract boolean execute(T data) throws Exception;

    /**
     * 解析Java对象
     *
     * @param data 消息
     * @return 反序列化对象
     * @throws Exception 异常
     */
    protected abstract T getMessage(byte[] data) throws Exception;

    /**
     * 重试
     */

    protected final Map<Long, Integer> retryCountData = new ConcurrentHashMap<>();
}
