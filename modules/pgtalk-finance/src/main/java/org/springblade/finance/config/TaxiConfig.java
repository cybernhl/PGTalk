package org.springblade.finance.config;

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
@ConfigurationProperties(prefix = "taxi")
public class TaxiConfig {

    private String qrCodeUrl;

    private String requestUrl;

}
