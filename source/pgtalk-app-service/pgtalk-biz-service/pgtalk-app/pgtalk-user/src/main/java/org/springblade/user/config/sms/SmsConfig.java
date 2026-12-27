package org.springblade.user.config.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * 短信配置
 *
 * @author Tyd
 * @date 2021/04/28 16:21
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "sms")
public class SmsConfig {
	public long expireTime;
	public int length;
	public int countLimit;
	private Duration smsIpLimitTime = Duration.ofMinutes(10);
	private int ipAddressSendSmsCount = 10;
}
