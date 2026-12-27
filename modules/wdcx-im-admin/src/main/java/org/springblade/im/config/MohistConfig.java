package org.springblade.im.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 墨攻水位
 *
 * @author Tyd
 * @date 2020/12/16 17:01
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "mohist")
public class MohistConfig {
    private String requestUrl;
    private String storeSernum;
    private String uid;
    private String pid;
    private String platForm;
    private String workId;
    private String secretKey;
    private String secretIV;
    private String merchantCode;
    private String moduleName;
}
