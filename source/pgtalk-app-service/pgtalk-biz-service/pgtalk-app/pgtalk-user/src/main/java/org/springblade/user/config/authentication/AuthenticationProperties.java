package org.springblade.user.config.authentication;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2021/07/13 11:09
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "authentication")
public class AuthenticationProperties {

	private String url = "https://rwa.moi.gov.tw:1443/integration/rwv2c2/";
	private String orgId = "54271660";
	private String apId = "PGT00";
	private String userId = "PGTalk";
	private String iss = "OdUOjvNjJKZZIipMZ03nh1FbqixtCMcB";
	private String sub = "綠色便民專案";
	private String jobId = "V2C201";
	private String opType = "RW";
	private String serverUrl = "http://192.168.1.23:8099/user/userAuth";
}
