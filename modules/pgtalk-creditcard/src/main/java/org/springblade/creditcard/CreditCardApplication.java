package org.springblade.creditcard;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.transaction.annotation.SeataCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/06/08 10:22
 */
@EnableDynamicTp
@EnableBladeFeign
@SeataCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class CreditCardApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_CREDIT_CARD_NAME, CreditCardApplication.class, args);
	}
}
