package org.springblade.im.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 大車隊
 *
 * @author Tyd
 * @date 2021/01/19 15:16
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "taxi")
public class TaxiConfig {

	private String requestUrl;

    private String filePath;

    private String ftpAddress;

	private String ftpPort;

    private String userName;

    private String password;

}
