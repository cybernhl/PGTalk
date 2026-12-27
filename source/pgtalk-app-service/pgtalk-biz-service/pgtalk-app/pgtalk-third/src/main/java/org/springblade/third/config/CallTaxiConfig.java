package org.springblade.third.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 大車隊
 *
 * @author Tyd
 * @date 2021/01/19 15:16
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "taxi.call")
public class CallTaxiConfig {

	private String requestUrl;

	private String serviceToken;

	private String companyId;

	private String companySecret;

	private String ocsType;

}
