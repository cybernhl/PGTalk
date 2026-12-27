package org.springblade.user.config.robot;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.launch.props.BladeProperties;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.Executor;

@Slf4j
@Component
@RefreshScope
@AllArgsConstructor
public class RobotNickNameConfig {
	private BladeProperties bladeProperties;
	public static final List<String> nickNamePool = Collections.synchronizedList(new ArrayList<>());
	public static final String NACOS_DATA_ID = "robot_nick_name_library.txt";
	public static final String NACOS_GROUP = "DEFAULT_GROUP";

	@Autowired
	public void init() throws NacosException {
		Properties properties = new Properties();
		properties.put("serverAddr", LauncherConstant.nacosAddr(bladeProperties.getEnv()));
		ConfigService configService = NacosFactory.createConfigService(properties);
		String defaultGroup = configService.getConfigAndSignListener(NACOS_DATA_ID, NACOS_GROUP, 60000, new Listener() {
			@Override
			public Executor getExecutor() {
				return null;
			}

			@Override
			public void receiveConfigInfo(String configInfo) {
				if (Func.isNotBlank(configInfo)) {
					nickNamePool.clear();
					nickNamePool.addAll(Func.toStrList("\\n", configInfo));
				}
			}
		});
		if (Func.isNotBlank(defaultGroup)) {
			nickNamePool.addAll(Func.toStrList("\\n", defaultGroup));
		}
	}

	public Integer getPoolCount() {
		return nickNamePool.size();
	}

	public String getNickName(Integer index) {
		return nickNamePool.get(index);
	}

}
