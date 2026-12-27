package org.springblade.friend.config;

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
@ConfigurationProperties(prefix = "friend")
public class FriendConfig {

	/**
	 * 開啟新版好友通過通知
	 */
    private boolean openNewFriendApplyPassNotice;
}
