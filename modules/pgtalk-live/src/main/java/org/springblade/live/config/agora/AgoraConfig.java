package org.springblade.live.config.agora;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * 声网
 *
 * @author Tyd
 * @date 2021/01/19 15:16
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "agora")
public class AgoraConfig {

    private String appId;

    private String appCertificate;

    private String customerId;

    private String customerSecret;

    private String requestUrl;

    private String callbackUrl;

    private String callbackSecret;

	private Boolean enableRecording;

	private String liveVideoWide;

	private String liveVideoHigh;

	private String liveScreencastCallbackSecret;

	/**
	 * 直播結束監聽時間
	 */
	private Duration liveFinishMonitorTime = Duration.ofMinutes(5);

	/**
	 * 投屏結束監聽時間
	 */
	private Duration liveScreencastMonitorTime = Duration.ofSeconds(60);

}
