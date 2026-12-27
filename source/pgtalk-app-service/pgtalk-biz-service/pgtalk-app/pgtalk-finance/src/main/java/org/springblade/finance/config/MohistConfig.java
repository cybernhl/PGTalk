package org.springblade.finance.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 墨攻水位
 *
 * @author Tyd
 * @date 2020/12/16 17:01
 */
@Data
@Component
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
