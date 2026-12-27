package org.springblade.im.connnection;

import com.corundumstudio.socketio.SocketIOServer;
import com.dtp.core.spring.EnableDynamicTp;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.PostConstruct;

@Slf4j
@EnableBladeFeign
@Configuration
@ComponentScan(basePackages = {"org.springblade.common", "org.springblade.im"})
@SpringBootApplication
@EnableScheduling
@EnableAsync
@EnableDynamicTp
public class ConnectApplication implements WebMvcConfigurer {

	@Autowired
	private ClientMapService clientService;
	@Autowired
	private SocketIOServer server;

	@PostConstruct
	public void init() {
		clientService.cleanAllClient();
		server.start();
		log.info("chatserver init....");
	}

	/**
	 * @param args
	 * @throws Exception
	 */
	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_CONNECT_NAME, ConnectApplication.class, args);
	}
}
