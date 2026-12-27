package org.springblade.activity.consumer.register;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.RecommendActivityStatisticsService;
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
 * 邀请返现
 *
 * @author Tyd
 */
@Component
@Slf4j
@RabbitListener(bindings = {
	@QueueBinding(
		value = @Queue(value = RabbitConstant.QUEUE_ACTIVITY_REGISTER_RECOMMEND, durable = "true"),
		exchange = @Exchange(value = RabbitConstant.EXCHANGE_RECOMMEND, type = ExchangeTypes.FANOUT))
})
public class RecommendRegisterActivityConsumer extends AbstractActivityConsumer<ImUser> {

	@Autowired
	private RecommendActivityStatisticsService recommendActivityStatisticsService;

	@Override
	public boolean execute(ImUser user) {
		if (user.getRecommandUserId() == null || user.getRecommandUserId() <= 0) {
			return true;
		}
		recommendActivityStatisticsService.handlingRecommendNum(user.getRecommandUserId(),user.getCreateTime());
		return true;
	}

	@Override
	public ImUser getContext(String msg) {
		return JSONObject.parseObject(msg, ImUser.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.推荐消息.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.注册活动.name();
	}
}
