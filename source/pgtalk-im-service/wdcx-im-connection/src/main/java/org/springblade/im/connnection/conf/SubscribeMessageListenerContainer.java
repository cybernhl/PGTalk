package org.springblade.im.connnection.conf;

import com.google.common.collect.Lists;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.listener.MessageSubscribeListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

import java.util.List;

/**
 * redis订阅配置
 *
 * @author Tyd
 * @date 2021/04/14 19:32
 */
@Configuration
public class SubscribeMessageListenerContainer {

	@Autowired
	private MessageSubscribeListener messageSubscribeListener;

	@Bean
	public MessageListenerAdapter messageListener() {
		return new MessageListenerAdapter(messageSubscribeListener);
	}

	@Bean
	public RedisMessageListenerContainer redisContainer(RedisConnectionFactory factory) {
		List<ChannelTopic> list = Lists.newArrayList();
		list.add(new ChannelTopic(IMConstants.ANNOUNCEMENT_NOTIFICATION));
		list.add(new ChannelTopic(IMConstants.CHANNEL_ANNOUNCEMENT_MESSAGE));
		list.add(new ChannelTopic(RedisConstant.ANCHOR_OPEN_NOTIFICATION));
		list.add(new ChannelTopic(IMConstants.LOTTERY_ACTIVITY_NOTIFICATION));
		final RedisMessageListenerContainer container = new RedisMessageListenerContainer();
		container.setConnectionFactory(factory);
		container.addMessageListener(messageListener(), list);
		return container;
	}
}
