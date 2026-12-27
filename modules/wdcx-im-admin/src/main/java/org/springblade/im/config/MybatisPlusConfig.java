package org.springblade.im.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * mybatis-plus
 *
 * @author Tyd
 * @date 2020/12/29 16:21
 */
@Configuration
public class MybatisPlusConfig {

	/**
	 * 自动填充
	 * @return
	 */
	@Bean
	public MetaObjectHandler metaObjectHandler() {
		return new MybatisMetaObjectHandler();
	}

}
