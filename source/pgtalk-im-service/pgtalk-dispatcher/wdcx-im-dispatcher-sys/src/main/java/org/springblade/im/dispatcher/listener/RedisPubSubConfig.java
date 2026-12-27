package org.springblade.im.dispatcher.listener;

import com.google.common.collect.Lists;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

import java.util.List;

/**
 * @author Tyd
 * @date 2020/09/02 22:41
 */
@Configuration
public class RedisPubSubConfig {

	@Autowired
	private MessageSubscribeListener messageSubscribeListener;

	@Bean
	public RedisMessageListenerContainer redisContainer(RedisConnectionFactory factory) {
		List<ChannelTopic> list = Lists.newArrayList();
		list.add(new ChannelTopic(RedisConstant.CHANNEL_SERVER));
		list.add(new ChannelTopic(IMConstants.CHANNEL_ANNOUNCEMENT_MESSAGE));
		final RedisMessageListenerContainer container = new RedisMessageListenerContainer();
		container.setConnectionFactory(factory);
		container.addMessageListener(messageListener(), list);
		return container;
	}

	/**
	 * 绑定消息监听者和接收监听的方法,必须要注入这个监听器，不然会报错
	 */
	@Bean
	public MessageListenerAdapter messageListener() {
		return new MessageListenerAdapter(messageSubscribeListener);
	}
}
