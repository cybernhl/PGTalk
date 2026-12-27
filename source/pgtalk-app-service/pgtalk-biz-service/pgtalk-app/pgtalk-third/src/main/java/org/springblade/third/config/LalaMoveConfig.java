package org.springblade.third.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * LalaMove外送配置
 *
 * @author Tyd
 * @date 2021/09/16 15:09
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "lalamove")
public class LalaMoveConfig {

	private String requestUrl;

	private String apiKey;

	private String secret;

	private Integer minTip = 20;

	private Integer maxTip = 200;
}
