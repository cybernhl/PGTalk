package org.springblade.operation.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 应用配置
 *
 * @author lgq
 * @date 2020/2/25 14:23
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "pgtalk.application")
public class ApplicationConfig {

    private String jzDownload;
	private String pgDownload;
	private String ipAddressUrl;
	private Boolean openIpCheck = false;

}
