package org.springblade.movie.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * Movie配置
 *
 * @author Tyd
 * @date 2021/09/02 10:11
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "movie")
public class MovieConfig {


	private String movieSecretKey = "REDACTED-SEE-ORIGINAL-ARCHIVE";

}
