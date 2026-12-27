package org.springblade.user.config.server;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/11/27 10:46
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "im")
@RefreshScope
public class ServerProperties {

    public String imServiceUrl;
}
