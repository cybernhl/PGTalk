package org.springblade.live.consumer;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.live.model.LiveRobotTaskMessage;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消費者
 * @author Tyd
 * @date 2021/12/13 16:24
 */
@Component
@Slf4j
@RabbitListener(bindings = {
	@QueueBinding(
		value = @Queue(value = RabbitConstant.QUEUE_LIVE_ROBOT_STOP_TASKS, durable = "true"),
		exchange = @Exchange(value = RabbitConstant.EXCHANGE_LIVE_ROBOT_STOP_TASKS, type = ExchangeTypes.TOPIC)),
}, ackMode = "AUTO")
public class LiveRobotStopTaskConsumer {

	@Autowired
	private RabbitAdmin rabbitAdmin;
	@Autowired
	private CustomizeDynamicConsumerContainer consumerContainer;

	@RabbitHandler
	public void process(String msg) {
		LiveRobotTaskMessage liveRobotTaskMessage = JSONObject.parseObject(msg, LiveRobotTaskMessage.class);
		Long recordId = liveRobotTaskMessage.getRecordId();
		Long anchorId = liveRobotTaskMessage.getAnchorId();
		log.info("主播：{}, 記錄：{},收到直播機器人結束任務消息===={}", anchorId, recordId, msg);
		String queue;
		Boolean stopDrama = liveRobotTaskMessage.getStopDrama();
		if (stopDrama) {
			queue = RabbitConstant.QUEUE_LIVE_ROBOT_DRAMA_MESSAGE + recordId;
		} else {
			queue = RabbitConstant.QUEUE_LIVE_ROBOT_MESSAGE + recordId;
		}
		// 刪除機器人劇本對話對列,交換機
		rabbitAdmin.deleteQueue(RabbitConstant.QUEUE_LIVE_ROBOT_DRAMA_MESSAGE + recordId);
		rabbitAdmin.deleteExchange(RabbitConstant.EXCHANGE_LIVE_ROBOT_DRAMA_MESSAGE + recordId);
		if (!stopDrama) {
			// 刪除機器人隊列,交換機
			rabbitAdmin.deleteQueue(RabbitConstant.QUEUE_LIVE_ROBOT_MESSAGE + recordId);
			rabbitAdmin.deleteExchange(RabbitConstant.EXCHANGE_LIVE_ROBOT_MESSAGE + recordId);
		}
		// 刪除本地緩存容器
		consumerContainer.customizeDynamicConsumerContainer.remove(RabbitConstant.QUEUE_LIVE_ROBOT_DRAMA_MESSAGE + recordId);
		if (!stopDrama) {
			consumerContainer.customizeDynamicConsumerContainer.remove(RabbitConstant.QUEUE_LIVE_ROBOT_MESSAGE + recordId);
		}
		SimpleMessageListenerContainer container = consumerContainer.customizeDynamicConsumerContainer.get(queue);
		if (Func.isNotEmpty(container)) {
			container.stop(() -> log.info("主播：{},記錄：{},容器已關閉", anchorId, recordId));
		}
	}

}
