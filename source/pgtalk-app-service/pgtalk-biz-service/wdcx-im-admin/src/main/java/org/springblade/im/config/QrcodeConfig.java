package org.springblade.im.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2021/09/13 17:58
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "qrcode")
public class QrcodeConfig {

	private String host;
}
