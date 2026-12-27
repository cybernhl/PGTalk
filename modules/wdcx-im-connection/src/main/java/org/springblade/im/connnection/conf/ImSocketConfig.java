package org.springblade.im.connnection.conf;

import cn.hutool.system.SystemUtil;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * socket配置
 *
 * @author Tyd
 * @date 2020/08/27 12:03
 */
@ConfigurationProperties(prefix = "im.service")
@Data
@Component
public class ImSocketConfig {

    private String local = SystemUtil.getHostInfo().getAddress();
    private int socket = 9092;

	private String chatSecretKey;

	public String getNodeData () {
		return local + "_" + socket;
	}
}

