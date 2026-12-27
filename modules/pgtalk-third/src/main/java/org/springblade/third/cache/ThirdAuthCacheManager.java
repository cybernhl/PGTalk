package org.springblade.third.cache;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/12/07 19:52
 */
@Component
public class ThirdAuthCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public void addAccessToken(String appId, Long userId, String accessToken, int expireTime) {
        String accessTokenKey = RedisConstant.getThirdAuthAccessTokenKey(appId, userId);
        bladeStringRedis.set(accessTokenKey, accessToken);
        bladeStringRedis.expire(accessTokenKey, expireTime);
    }

    public String getAccessToken(String appId, Long userId) {
        String accessTokenKey = RedisConstant.getThirdAuthAccessTokenKey(appId, userId);
        return bladeStringRedis.get(accessTokenKey);
    }

    public void addRefreshToken(String appId, Long userId, String refreshToken, int expireTime) {
        String rhTokenKey = RedisConstant.getThirdAuthRefreshTokenKey(appId, userId);
        bladeStringRedis.set(rhTokenKey, refreshToken);
        bladeStringRedis.expire(rhTokenKey, expireTime);
    }

    public String getRefreshToken(String appId, Long userId) {
        String rhTokenKey = RedisConstant.getThirdAuthRefreshTokenKey(appId, userId);
        return bladeStringRedis.get(rhTokenKey);
    }

    public void setThirdAuth(String appId, Long userId, String code) {
        String authKey = RedisConstant.getThirdAuthKey(appId, code);
        bladeStringRedis.set(authKey, userId + "");
        bladeStringRedis.expire(authKey, (int) TimeUnit.MINUTES.toSeconds(5));
    }

    public String getThirdAuth(String appId, String authCode) {
        return bladeStringRedis.get(RedisConstant.getThirdAuthKey(appId, authCode));
    }
}
