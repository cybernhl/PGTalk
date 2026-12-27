package org.springblade.im.push.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * airship配置
 *
 * @author Tyd
 * @date 2020/11/19 20:35
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "airship")
public class AirShipConfig {

    private String appKey;
    private String masterSecret;

}
