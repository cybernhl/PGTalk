package org.springblade.user.config.robot;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 谷歌云存储
 *
 * @author Tyd
 * @date 2021/07/21 10:06
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "live.robot")
public class LiveRobotConfig {
	private String filePath;
	private String prefix;
	private String suffix;
	private Integer digits = 7;
	private Integer length = 3;
	private Integer currentNum;
}
