package org.springblade.activity.consumer.popular;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.config.ActivityProperties;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.PopularizeRecordsService;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.user.entity.ImUser;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 铁粉计划
 *
 * @author Tyd
 * @date 2021/06/15 16:20
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_ACTIVITY_POPULAR_JOIN, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_RECOMMEND, type = ExchangeTypes.FANOUT)))
public class PopularizeActivityConsumer extends AbstractActivityConsumer<ImUser> {

	@Autowired
	private PopularizeRecordsService popularizeRecordsService;
	@Autowired
	private ActivityProperties activityProperties;
	private static final Integer defaultPopularExpiredTime = 3;

	@Override
	public boolean execute(ImUser user) {
		if (user.getRecommandUserId() == null || user.getRecommandUserId() <= 0) {
			return true;
		}
		// 推广有效期
		long createTime = user.getCreateTime();
		Integer popularExpiredTime = activityProperties.getPopularExpiredTime();
		popularExpiredTime = popularExpiredTime == null ? defaultPopularExpiredTime : popularExpiredTime;
		Date now = new Date();
		if (DateUtils.plusDays(new Date(createTime), popularExpiredTime).before(now)) {
			return true;
		}
		Boolean success = popularizeRecordsService.createRecords(user.getRecommandUserId(), user.getId());
		return success != null && success;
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
		return ActivityEnums.铁粉计划.name();
	}
}
