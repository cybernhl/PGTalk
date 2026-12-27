package org.springblade.finance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * LinePay支付
 *
 * @author Tyd
 * @date 2021/07/14 11:16
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "linepay")
public class LinePayConfig {

	private String requestUrl;

	private String channelId;

	private String channelSecret;

	private String remittanceAppCallbackUrl;

	private String remittanceWebCallbackUrl;

	private String diamondWebCallbackUrl;
}
