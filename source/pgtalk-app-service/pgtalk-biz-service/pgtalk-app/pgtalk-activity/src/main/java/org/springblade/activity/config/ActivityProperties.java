package org.springblade.activity.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2021/06/17 10:41
 */
@RefreshScope
@Component
@ConfigurationProperties(prefix = "activity")
@Data
public class ActivityProperties {

	private Integer popularExpiredTime;
}
