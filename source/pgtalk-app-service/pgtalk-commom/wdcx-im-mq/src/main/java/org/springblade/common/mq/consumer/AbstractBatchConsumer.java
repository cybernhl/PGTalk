package org.springblade.common.mq.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;

import java.util.List;

/**
 * 同步消费类
 *
 * @author Tyd
 * @date 2020/07/17 11:46
 */

@Slf4j
public abstract class AbstractBatchConsumer<T> {

    @RabbitHandler
    public void onMessageBatch(List<byte[]> messages) {
        try {
            List<T> list = this.getMessage(messages);
            this.execute(list);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    /**
     * 执行异步队列
     *
     * @param data 消息
     * @return 业务是否成功
     * @throws Exception 异常
     */
    public abstract boolean execute(List<T> data) throws Exception;

    /**
     * 解析Java对象
     *
     * @param data 消息
     * @return 反序列化对象
     * @throws Exception 异常
     */
    protected abstract List<T> getMessage(List<byte[]> data) throws Exception;

    public abstract String getConsumerType();
}
