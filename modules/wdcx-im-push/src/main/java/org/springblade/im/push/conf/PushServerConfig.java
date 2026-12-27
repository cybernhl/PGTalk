package org.springblade.im.push.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * pushServer配置
 *
 * @author Tyd
 * @date 2021/06/29 9:35
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "pushserver")
public class PushServerConfig {

    private String appKey;

    private String requestUrl;
}
