package org.springblade.user;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.transaction.annotation.SeataCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * PGTalk用户
 *
 * @author Tyd
 * @date 2021/06/07 15:04
 */
@EnableDynamicTp
@EnableBladeFeign
@SeataCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class PGTalkUserApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_USER_NAME, PGTalkUserApplication.class, args);
	}

}
