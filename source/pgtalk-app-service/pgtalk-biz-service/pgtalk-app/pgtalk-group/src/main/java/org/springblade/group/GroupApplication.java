package org.springblade.group;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.transaction.annotation.SeataCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 群组
 *
 * @author Tyd
 * @date 2021/06/09 15:13
 */
@EnableDynamicTp
@EnableBladeFeign
@SeataCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class GroupApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_GROUP_NAME, GroupApplication.class, args);
	}
}
