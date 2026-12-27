package org.springblade.finance.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 17:04
 */
@Getter
@Setter
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "pipay")
public class PiPayConfig {

    private String requestUrl;

    private String appId;

    private String secretCode;

    private String callbackUrl;

	private String successReturnUrl;

	private String failReturnUrl;

}
