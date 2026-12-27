package org.springblade.third.config.cqhaircut;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * CQ理发店
 *
 * @author Tyd
 * @date 2021/04/12 14:32
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "cqhaircut")
public class CqHaircutConfig {

    private String userInfoUrl;

    private String rechargeUrl;

    private String secretKey;

    private String secretIv;
}
