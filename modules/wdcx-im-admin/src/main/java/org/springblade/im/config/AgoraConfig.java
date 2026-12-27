package org.springblade.im.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

/**
 * 声网
 *
 * @author Tyd
 * @date 2021/01/19 15:16
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "agora")
public class AgoraConfig {

    private String appId;

    private String appCertificate;

    private String customerId;

    private String customerSecret;

    private String requestUrl;

	private String liveVideoWide;

	private String liveVideoHigh;

}
