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
@ConfigurationProperties(prefix = "group")
public class GroupConfig {

	/**
	 * 发送申请人入群成功通知
	 */
	private boolean sendApplyUserJoinGroupSuccessNotice;
}
