package org.springblade.im.connnection.conf;

import com.corundumstudio.socketio.SocketIOServer;
import com.corundumstudio.socketio.Transport;
import com.corundumstudio.socketio.annotation.SpringAnnotationScanner;
import org.springblade.im.connnection.service.chat.ImAuthorizationListener;
import org.springblade.im.connnection.service.chat.ImExceptionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/08/21 19:27
 */
@Configuration
public class SocketIOConfig {

	@Autowired
	private ImAuthorizationListener authorizationListener;

	@Autowired
	private ImExceptionListener exceptionListener;

	@Autowired
	private ImSocketConfig imSocketConfig;

	@Bean
	public SocketIOServer socketIOServer() {
		com.corundumstudio.socketio.Configuration config = new com.corundumstudio.socketio.Configuration();
		config.setHostname(imSocketConfig.getLocal());
		config.setPort(imSocketConfig.getSocket());
		config.setTransports(Transport.WEBSOCKET, Transport.POLLING);
		config.setPingTimeout(10000);
		config.setPingInterval(5000);
		config.setUpgradeTimeout(180000);
		config.setExceptionListener(exceptionListener);
		config.setMaxFramePayloadLength(10 * 1024 * 1024);
		config.setMaxHttpContentLength(10 * 1024 * 1024);
		config.setAuthorizationListener(authorizationListener);
		return new SocketIOServer(config);
	}


	/**
	 * 用于扫描netty-socketio的注解，比如 @OnConnect、@OnEvent
	 */
	@Bean
	public SpringAnnotationScanner springAnnotationScanner() {
		return new SpringAnnotationScanner(socketIOServer());
	}

}
