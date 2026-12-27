package org.springblade.user.config.oss;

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
@ConfigurationProperties(prefix = "google.cloud.storage")
public class GoogleCloudStorageConfig {
	private String cdnUrl;
	private String domain;
	private String storageBucket;
	private String apiKey;
	private String authDomain;
	private String databaseURL;
}
