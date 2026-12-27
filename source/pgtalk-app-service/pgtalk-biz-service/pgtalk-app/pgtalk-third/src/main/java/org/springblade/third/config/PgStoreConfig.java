package org.springblade.third.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * PG商城
 *
 * @author Tyd
 * @date 2022/04/08 18:03
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "pgstore")
public class PgStoreConfig {

	private String requestUrl;

	private String appId;

	private String dataKey;

	private String secretKey;

}
