package org.springblade.activity.consumer.register;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.consumer.AbstractActivityConsumer;
import org.springblade.activity.enums.ActivityEnums;
import org.springblade.activity.enums.ConsumerEnums;
import org.springblade.activity.service.RegisterActivityService;
import org.springblade.common.enums.YesNoEnum;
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
 * 修改推薦碼
 * @author Tyd
 * @date 2020/06/30 15:35
 */
@Component
@Slf4j
@RabbitListener(bindings = @QueueBinding(
	value = @Queue(value = RabbitConstant.QUEUE_ACTIVITY_REGISTER_UPDATE_RECOMMEND_USER, durable = "true"),
	exchange = @Exchange(value = RabbitConstant.EXCHANGE_UPDATE_RECOMMEND_USER, type = ExchangeTypes.FANOUT)))
public class UpdateRecommendCodeActivityConsumer extends AbstractActivityConsumer<ImUser> {

	@Autowired
	private RegisterActivityService registerActivityService;

	@Override
	public boolean execute(ImUser user) {
		registerActivityService.processRegisterActivity(user, null, YesNoEnum.是.getCode());
		return true;
	}

	@Override
	public ImUser getContext(String msg) {
		return JSONObject.parseObject(msg, ImUser.class);
	}

	@Override
	public String getConsumerType() {
		return ConsumerEnums.修改推薦人.name();
	}

	@Override
	public String getActivityType() {
		return ActivityEnums.注册活动.name();
	}
}
