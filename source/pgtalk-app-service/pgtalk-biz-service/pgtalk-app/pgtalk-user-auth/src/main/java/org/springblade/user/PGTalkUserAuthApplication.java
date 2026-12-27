package org.springblade.user;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * PGTalk用户
 *
 * @author Tyd
 * @date 2021/06/07 15:04
 */
@EnableDynamicTp
@EnableBladeFeign
@SpringCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class PGTalkUserAuthApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_USER_AUTH_NAME, PGTalkUserAuthApplication.class, args);
	}

}
