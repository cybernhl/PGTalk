package org.springblade.common.config.token;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * jwt配置
 *
 * @author Tyd
 * @date 2021/05/07 15:33
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {
	private String secret;
	private long expire;
	private String header;
	private int refreshDay;
}
