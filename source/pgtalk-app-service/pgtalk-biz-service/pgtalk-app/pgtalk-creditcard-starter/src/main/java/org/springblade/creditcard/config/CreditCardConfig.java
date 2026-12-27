package org.springblade.creditcard.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 信用卡配置
 *
 * @author Tyd
 * @date 2021/09/08 17:54
 */
@Data
@RefreshScope
@Configuration(proxyBeanMethods = false)
@ConfigurationProperties(prefix = "creditcard")
public class CreditCardConfig {

	private String type;

	private String webCallbackUrl;

}
