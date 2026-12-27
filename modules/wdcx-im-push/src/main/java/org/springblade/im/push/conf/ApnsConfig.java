package org.springblade.im.push.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 极光推送
 *
 * @author Tyd
 * @date 2020/09/29 15:42
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "apns")
public class ApnsConfig {

    private String credential;
    private String password;
    private String topic;
    private String production;

}
