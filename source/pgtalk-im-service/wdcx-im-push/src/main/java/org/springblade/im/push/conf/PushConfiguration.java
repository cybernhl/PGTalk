package org.springblade.im.push.conf;

import org.springblade.im.push.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * 推送配置
 *
 * @author Tyd
 * @date 2021/05/10 11:43
 */
@Configuration
public class PushConfiguration {

	@Autowired
	private JpushConfig jpushConfig;

	@Autowired
	private AirShipConfig airShipConfig;

	@Autowired
	private ApnsConfig apnsConfig;

	@Autowired
	private AliYunPushConfig aliYunPushConfig;

	@Autowired
	private Environment environment;

	@Bean
	public JpushUtil jpushUtil() {
		return new JpushUtil(jpushConfig);
	}

	@Bean
	public AirShipUtil airShipUtil() {
		return new AirShipUtil(airShipConfig);
	}

	@Bean
	public ApnsUtil apnsUtil() {
		return new ApnsUtil(apnsConfig);
	}

	@Bean
	public AliYunPushUtil aliYunPushUtil () {
		return new AliYunPushUtil(aliYunPushConfig);
	}

	@Bean
	public FireBaseUtil fireBaseUtil () {
		return new FireBaseUtil(environment.getActiveProfiles()[0]);
	}
}
