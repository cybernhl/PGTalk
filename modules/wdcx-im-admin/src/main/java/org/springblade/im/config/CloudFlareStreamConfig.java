package org.springblade.im.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/11/28 14:17
 */
@RefreshScope
@Data
@Configuration
@ConfigurationProperties(prefix = "cloudflare.stream")
public class CloudFlareStreamConfig {
    private String requestUrl;
    private String authKey;
    private String accountId;
    private String email;
}
