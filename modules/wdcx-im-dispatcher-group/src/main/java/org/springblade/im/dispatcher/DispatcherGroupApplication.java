package org.springblade.im.dispatcher;

import com.dtp.core.spring.EnableDynamicTp;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.launch.BladeApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author azx
 */
@EnableDynamicTp
@EnableAsync
@ComponentScan(basePackages = {"org.springblade.common", "org.springblade.im"})
@SpringBootApplication
@EnableConfigurationProperties
@Slf4j
public class DispatcherGroupApplication {

    public static void main(String[] args) {
        BladeApplication.run(LauncherConstant.APPLICATION_IM_DISPATCHER_GROUP_NAME, DispatcherGroupApplication.class, args);
    }
}
