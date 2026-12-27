package org.springblade.feed.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Life配置
 *
 * @author Tyd
 * @date 2021/09/02 10:11
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "life")
public class LifeConfig {

	private Integer lifePeriod = 7;

	private Duration liveReadExpiredTime = Duration.ofDays(15);

	private String lifeSecretKey = "REDACTED-SEE-ORIGINAL-ARCHIVE";

}
