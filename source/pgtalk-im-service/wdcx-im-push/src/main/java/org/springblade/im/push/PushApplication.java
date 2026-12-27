package org.springblade.im.push;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 推送
 *
 * @author Tyd
 * @date 2020-11-12 10:35
 */
@EnableDynamicTp
@EnableBladeFeign
@SpringBootApplication
public class PushApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_PUSH_NAME, PushApplication.class, args);
	}

}
