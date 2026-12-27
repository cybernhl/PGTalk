package org.springblade.im.connnection.listener;

import lombok.extern.slf4j.Slf4j;
import org.springblade.im.connnection.listener.factory.SubscribeMessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/08/03 13:15
 */
@Slf4j
@Component
public class MessageSubscribeListener implements MessageListener {

    @Autowired
    private SubscribeMessageFactory subscribeMessageFactory;

	@Override
	public void onMessage(Message message, byte[] bytes) {
		log.info("订阅消息: {}", message);
		String body = new String(message.getBody());
		String channel = new String(message.getChannel());
		subscribeMessageFactory.getSubscribeMessageService(channel).process(body);
	}
}
