package org.springblade.im.connnection.conf;

import org.springframework.amqp.rabbit.listener.MessageListenerContainer;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Iterator;

/**
 * rabbit
 *
 * @author Tyd
 * @date 2021/04/30 9:36
 */
@Component
public class RabbitListenerRunner implements ApplicationRunner {

	private final RabbitListenerEndpointRegistry registry;

	@Autowired
	public RabbitListenerRunner(RabbitListenerEndpointRegistry registry) {
		this.registry = registry;
	}

	@Override
	public void run(ApplicationArguments args) {
		Collection<MessageListenerContainer> containers = registry.getListenerContainers();
		Iterator<MessageListenerContainer> iterator = containers.iterator();
		while (iterator.hasNext()) {
			MessageListenerContainer next = iterator.next();
			if (!next.isRunning()) {
				next.start();
			}
		}
	}
}
