package org.springblade.live.config.live;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 直播分享
 *
 * @author Tyd
 * @date 2021/08/27 9:56
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "live.share")
@RefreshScope
public class LiveShareConfig {

	private String defaultLiveSharePage;

	private boolean enabledShareLife = false;
}
