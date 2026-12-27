package org.springblade.activity.consumer.recommend;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.ConsumerPresentationActivityService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.finance.entity.ConsumerPresentationRecordActivity;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;



/**
 * 消費滿額贈送活動
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_CONSUMER_PRESENTATION, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_CONSUMER_PRESENTATION, type = ExchangeTypes.FANOUT)))
public class ConsumerPresentationActivityConsumer extends AbstractActivityConsumer<ConsumerPresentationRecordActivity> {

	@Autowired
	private ConsumerPresentationActivityService consumerPresentationActivityService;

	@Override
	public boolean execute(ConsumerPresentationRecordActivity consumerActivity) {
		consumerPresentationActivityService.getSingleConsumerPresentation(consumerActivity.getUserId(),consumerActivity.getDestId(),consumerActivity.getRealMoney());
		return true;
	}

	@Override
	public ConsumerPresentationRecordActivity getContext(String msg) {
		return JSONObject.parseObject(msg, ConsumerPresentationRecordActivity.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.消費滿額贈送消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.消費滿額贈送.name();
	}
}
