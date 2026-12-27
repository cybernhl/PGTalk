package org.springblade.live.config.voice;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2021/08/13 17:12
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "voice.message")
@RefreshScope
public class VoiceConf {

	/**
	 * 是否发送消息
	 */
	private int enabled;
}
