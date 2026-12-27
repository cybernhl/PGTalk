package org.springblade.activity.consumer.talkMoney;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.ITalkMoneyActivityService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.feed.entity.FeedFans;
import org.springblade.im.finance.enums.ActivityType;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2021/06/15 20:07
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_ACTIVITY_TALK_MONEY_FEED_SUBSCRIBE, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_FEED_SUBSCRIBE, type = ExchangeTypes.FANOUT)))
public class FeedSubscribeTalkMoneyConsumer extends AbstractActivityConsumer<FeedFans> {

	@Autowired
	private ITalkMoneyActivityService talkMoneyActivityService;


	@Override
	public boolean execute(FeedFans fans) {
		talkMoneyActivityService.processingActivity(fans.getFansUserId(), fans.getFeedUserId(), ActivityType.Life关注.getCode());
		return true;
	}

	@Override
	public FeedFans getContext(String msg) {
		return JSONObject.parseObject(msg, FeedFans.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.LIFE追踪消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.TalkMoney.name();
	}

}
