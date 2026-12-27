package org.springblade.common.cache.user;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/12/07 19:24
 */
@Component
public class TokenCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public String getAppToken(String userId) {
        return bladeStringRedis.get(RedisConstant.APP_TOKEN.concat(userId));
    }

    public String getWebToken(String userId) {
        return bladeStringRedis.get(RedisConstant.WEB_TOKEN.concat(userId));
    }

    public void deleteAppToken(String userStr) {
        bladeStringRedis.del(RedisConstant.APP_TOKEN.concat(userStr));
    }
}
