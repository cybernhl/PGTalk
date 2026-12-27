package org.springblade.third.config.duowallet;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 声网
 *
 * @author Tyd
 * @date 2021/01/19 15:16
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "duoduowallet")
public class DouWalletConfig {

    private String requestUrl;

    private String platform;

    private String currencyId;

    private String secretKey;

    private String secretIv;

}
