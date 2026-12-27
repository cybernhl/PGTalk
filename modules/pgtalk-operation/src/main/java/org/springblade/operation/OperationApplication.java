package org.springblade.operation;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.transaction.annotation.SeataCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 运营
 *
 * @author Tyd
 * @date 2021/06/07 14:07
 */
@EnableDynamicTp
@EnableBladeFeign
@SeataCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class OperationApplication {
	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_OPERATION_NAME, OperationApplication.class, args);
	}
}
