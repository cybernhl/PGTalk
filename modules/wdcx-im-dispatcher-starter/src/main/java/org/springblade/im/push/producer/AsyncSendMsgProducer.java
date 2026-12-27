package org.springblade.im.push.producer;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.entity.NoticeMessage;
import org.springblade.common.mq.producer.IProducer;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息异步转发
 *
 * @author Tyd
 * @date 2020/07/06 19:28
 */
@Component
@Slf4j
public class AsyncSendMsgProducer implements IProducer {

    @Autowired
    private RabbitTemplate rabbitmqTemplate;

    @Override
    public void send(byte[] data, String exchange, String routingKey, CorrelationData correlationData) {
		try {
			Message msg = MessageBuilder.withBody(data).build();
			rabbitmqTemplate.convertAndSend(exchange, routingKey, msg, correlationData);
		} catch (Exception e) {
			log.error("RabbitMq發送消息失敗：{}",e.getMessage(), e);
		}
    }

    public void send(ImMessage message, String exchange, String routingKey, CorrelationData correlationData) {
        try {
            Message msg = MessageBuilder.withBody(SerializingUtil.serialize(message)).build();
            rabbitmqTemplate.convertAndSend(exchange, routingKey, msg, correlationData);
        } catch (Exception e) {
			log.error("RabbitMq發送消息失敗：{}",e.getMessage(), e);
        }
    }

    public void send(ForwardMessage forwardMessage, String exchange, String routingKey, CorrelationData correlationData) {
        try {
            Message msg = MessageBuilder.withBody(SerializingUtil.serialize(forwardMessage)).build();
            rabbitmqTemplate.convertAndSend(exchange, routingKey, msg, correlationData);
        } catch (Exception e) {
			log.error("RabbitMq發送消息失敗：{}",e.getMessage(), e);
        }
    }

    public void send(NoticeMessage noticeMessage, String exchange, String routingKey, CorrelationData correlationData) {
        try {
            Message msg = MessageBuilder.withBody(SerializingUtil.serialize(noticeMessage)).build();
            rabbitmqTemplate.convertAndSend(exchange, routingKey, msg, correlationData);
        } catch (Exception e) {
			log.error("RabbitMq發送消息失敗：{}",e.getMessage(), e);
        }
    }
}
