package org.springblade.im.mq.producer;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 异步发送Direct消息，消息协议Json
 *
 * @author Tyd
 * @date 2021/06/15 11:34
 */
@Slf4j
@Component
public class JsonMsgProducer {

	@Autowired
	private RabbitTemplate rabbitTemplate;

	public void send(String context, String exchange) {
		CorrelationData correlationData = new CorrelationData(IdWorker.get32UUID());
		this.rabbitTemplate.convertAndSend(exchange, "", context,correlationData);
	}

	/**
	 * 發送延遲消息
	 * @param context 內容
	 * @param exchange 交換機
	 * @param routingKey 路由
	 * @param delayTime 延遲時間 秒
	 */
	public void sendDelayMsg(String context, String exchange, String routingKey, Integer delayTime) {
		CorrelationData correlationData = new CorrelationData(IdWorker.get32UUID());
		this.rabbitTemplate.setMandatory(false);
		this.rabbitTemplate.convertAndSend(exchange, routingKey, context, message -> {
			// 设置延迟毫秒值
			message.getMessageProperties().setDelay(delayTime * 1000);
			return message;
		}, correlationData);
	}
}
