package org.springblade.movie;

import com.dtp.core.spring.EnableDynamicTp;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.cloud.feign.EnableBladeFeign;
import org.springblade.core.launch.BladeApplication;
import org.springblade.core.transaction.annotation.SeataCloudApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author Tyd
 * @date 2021/06/10 11:34
 */
@EnableDynamicTp
@EnableBladeFeign
@SeataCloudApplication
@ComponentScan(basePackages = {"org.springblade"})
public class MovieApplication {

	public static void main(String[] args) {
		BladeApplication.run(LauncherConstant.APPLICATION_IM_MOVIE_NAME, MovieApplication.class, args);
	}
}
