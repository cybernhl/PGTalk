package org.springblade.finance;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.transaction.annotation.SeataCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 资金
 *
 * @author Tyd
 * @date 2021/06/09 14:34
 */
@EnableDynamicTp
@EnableBladeFeign
@SeataCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class FinanceApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_FINANCE_NAME, FinanceApplication.class, args);
	}
}
