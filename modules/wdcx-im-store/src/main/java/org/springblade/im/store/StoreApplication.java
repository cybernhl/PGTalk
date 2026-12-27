package org.springblade.im.store;

import com.dtp.core.spring.EnableDynamicTp;
import org.mybatis.spring.annotation.MapperScan;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.launch.BladeApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author azx
 */
@EnableDynamicTp
@MapperScan("org.springblade.im.store.mapper")
@SpringCloudApplication
@ComponentScan("org.springblade.im")
public class StoreApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_STORE_NAME, StoreApplication.class, args);
	}

}
