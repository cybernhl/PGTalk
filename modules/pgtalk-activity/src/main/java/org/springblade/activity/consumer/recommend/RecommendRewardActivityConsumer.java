package org.springblade.activity.consumer.recommend;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.RecommendActivityService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.user.entity.ImUser;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 推荐活动
 * @author Tyd
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_ACTIVITY_RECOMMEND, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_RECHARGE, type = ExchangeTypes.FANOUT)))
public class RecommendRewardActivityConsumer extends AbstractActivityConsumer<ImUser> {

	@Autowired
	private RecommendActivityService recommendActivityService;

	@Override
	public boolean execute(ImUser user) {
		recommendActivityService.handlingRecommendedActivities(user.getId());
		return true;
	}

	@Override
	public ImUser getContext(String msg) {
		return JSONObject.parseObject(msg, ImUser.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.充值消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.推荐活动.name();
	}
}
