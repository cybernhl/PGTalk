package org.springblade.live.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.ChatStatus;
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
		value = @Queue(value = RabbitConstant.QUEUE_VOICE_UPDATE_OFFLINE_STATUS, durable = "true"),
		exchange = @Exchange(value = RabbitConstant.EXCHANGE_LOGOUT, type = ExchangeTypes.FANOUT)),
})
public class UpdateOfflineStatusConsumer extends AbstractVoiceConsumer<Long> {

	@Autowired
	private VoiceChatUserService voiceChatUserService;

	@Override
	public boolean execute(Long userId) {
		// 声聊主播状态
		VoiceChatUser voiceChatUser = voiceChatUserService.getByUserId(userId);
		voiceChatUserService.updateChatStatus(voiceChatUser, ChatStatus.OFFLINE);
		return true;
	}

	@Override
	public Long getContext(String msg) {
		return Long.parseLong(msg);
	}
}
