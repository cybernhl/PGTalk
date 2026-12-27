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
@ConfigurationProperties(prefix = "aliyun.oss")
public class AliYunOssConfig {

    private String domain;
    private String endPoint;
    private String bucketName;
    private String prefix;
    private String cdnUrl;
}
