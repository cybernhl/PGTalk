package org.springblade.im.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 17:04
 */
@Data
@Slf4j
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "creditcard.sinopac.sftp")
public class SinopacSettlementConfig {

	private String requestUrl;

	private String filePath;

	private String ftpAddress;

	private String ftpPort;

	private String userName;

	private String password;

}
