package org.springblade.common.cache;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 语言
 *
 * @author Tyd
 * @date 2021/06/10 16:47
 */
@Component
@Slf4j
public class LanguageCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	/**
	 * 语言设置
	 *
	 * @param userId   用户Id
	 * @param language 语言
	 */
	public void setUserLanguage(String userId, String language) {
		if (StringUtils.isNotBlank(language)) {
			bladeStringRedis.hSet(RedisConstant.USER_LANGUAGE_CONFIG, userId, language);
		}
	}

	public String getUserLanguage(String userId) {
		return bladeStringRedis.hGet(RedisConstant.USER_LANGUAGE_CONFIG, userId);
	}

}
