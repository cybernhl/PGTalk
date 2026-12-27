package org.springblade.live.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 短链接
 *
 * @author Tyd
 * @date 2021/08/26 10:21
 */
@Data
@RefreshScope
@Component
@ConfigurationProperties(prefix = "shorturl")
public class ShortUrlProperties {

	/**
	 * 默认地址
	 */
	private String defaultUrl;

	/**
	 * 匹配路径
	 */
	private String matchPath;

	/**
	 * 短网址类型，支持：local
	 */
	private String type;

	/**
	 * 短网址失效时间
	 */
	private Duration ttl = Duration.ofDays(365);

	/**
	 * host
	 */
	private String host;
}
