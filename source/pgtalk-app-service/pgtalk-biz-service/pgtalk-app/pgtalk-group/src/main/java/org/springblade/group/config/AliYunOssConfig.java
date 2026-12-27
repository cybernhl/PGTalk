package org.springblade.group.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * @author Tyd
 * @date 2020/11/28 14:17
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "aliyun.oss")
public class AliYunOssConfig {

    private String domain;
    private String cdnUrl;
	private String realPath;
}
