package org.springblade.live.consumer;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.service.VoiceChatUserService;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 推送消息消费者
 *
 * @author Tyd
 * @date 2020/06/30 15:35
 */

@Component
@Slf4j
@RabbitListener(bindings = {
	@QueueBinding(
		value = @Queue(value = RabbitConstant.QUEUE_VOICE_CREATE_USER, durable = "true"),
		exchange = @Exchange(value = RabbitConstant.EXCHANGE_REGISTER, type = ExchangeTypes.FANOUT)),
})
public class CreateUserConsumer extends AbstractVoiceConsumer<ImUser> {

	@Autowired
	private VoiceChatUserService voiceChatUserService;

	@Override
	public boolean execute(ImUser user) {
		VoiceChatUser voiceChatUser = voiceChatUserService.createVoiceChatUser(user.getId());
		if (voiceChatUser.getId() != null) {
			return true;
		}
		log.info("插入失败，重新返回队列处理,用户Id: {}", user.getId());
		return false;
	}

	@Override
	public ImUser getContext(String msg) {
		return JSONObject.parseObject(msg, ImUser.class);
	}
}
