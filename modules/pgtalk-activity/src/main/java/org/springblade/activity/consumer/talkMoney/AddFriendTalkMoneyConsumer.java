package org.springblade.activity.consumer.talkMoney;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.ITalkMoneyActivityService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.finance.enums.ActivityType;
import org.springblade.im.friend.entity.Friend;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2021/06/15 20:36
 */
@Component
@Slf4j
@RabbitListener(bindings = {
	@QueueBinding(
		value = @Queue(value = RabbitConstant.QUEUE_ACTIVITY_TALK_MONEY_ADD_FRIEND, durable = "true"),
		exchange = @Exchange(value = RabbitConstant.EXCHANGE_ADD_FRIEND, type = ExchangeTypes.FANOUT)),
})
public class AddFriendTalkMoneyConsumer extends AbstractActivityConsumer<Friend> {

	@Autowired
	private ITalkMoneyActivityService talkMoneyActivityService;

	@Override
	public boolean execute(Friend friend) {
		talkMoneyActivityService.processingActivity(friend.getUserId(), friend.getFriendId(), ActivityType.站内交友.getCode());
		talkMoneyActivityService.processingActivity(friend.getFriendId(), friend.getUserId(), ActivityType.站内交友.getCode());
		return true;
	}

	@Override
	public Friend getContext(String msg) {
		return JSONObject.parseObject(msg, Friend.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.添加好友消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.TalkMoney.name();
	}
}
