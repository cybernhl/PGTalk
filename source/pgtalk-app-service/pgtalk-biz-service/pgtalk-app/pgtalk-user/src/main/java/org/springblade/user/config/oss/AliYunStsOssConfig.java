package org.springblade.user.config.oss;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/11/28 14:17
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "aliyun.sts")
public class AliYunStsOssConfig {

	private String accessKeyID;
	private String accessKeySecret;
	private String roleArn;
	private String roleSessionName;
	private Long tokenExpireTime;
}
