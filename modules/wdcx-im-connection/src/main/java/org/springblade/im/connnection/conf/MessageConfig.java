package org.springblade.im.connnection.conf;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

/**
 * 消息配置
 *
 * @author Tyd
 * @date 2022/04/19 16:00
 */
@Data
@RefreshScope
@Configuration
@ConfigurationProperties(prefix = "im.message")
public class MessageConfig {

    private boolean enabledOfflineSysNoticeGroup = false;

    private Integer offlineReadQueueScanCount = 100000;

    private boolean enabledNewOfflineReadQueue = false;
}
