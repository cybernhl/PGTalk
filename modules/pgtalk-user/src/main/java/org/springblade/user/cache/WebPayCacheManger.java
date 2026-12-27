package org.springblade.user.cache;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/12/08 11:32
 */
@Component
public class WebPayCacheManger {

    private static final int EXPIRED_TIME = 300;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public void setWebPayCode(String loginCode) {
        bladeStringRedis.set(RedisConstant.WEB_PAY_CODE + loginCode, loginCode);
        bladeStringRedis.expire(RedisConstant.WEB_PAY_CODE + loginCode, EXPIRED_TIME);
    }

    public String getWebPayCode(String loginCode) {
        return bladeStringRedis.get(RedisConstant.WEB_PAY_CODE + loginCode);
    }

    public String getAuthLogin(String loginCode) {
        return bladeStringRedis.get(RedisConstant.WEB_PAY_AUTH + loginCode);
    }

    public void setAuthLogin(String loginCode, long userId) {
        bladeStringRedis.set(RedisConstant.WEB_PAY_AUTH + loginCode, userId + "");
    }

    public void deleteAuthLogin(String loginCode) {
        bladeStringRedis.del(RedisConstant.WEB_PAY_AUTH + loginCode);
    }

    public String getScan(String loginCode) {
        return bladeStringRedis.get(RedisConstant.WEB_PAY_SCAN + loginCode);
    }

    public void setScan(String loginCode) {
        bladeStringRedis.set(RedisConstant.WEB_PAY_SCAN + loginCode, loginCode);
        bladeStringRedis.expire(RedisConstant.WEB_PAY_SCAN + loginCode, EXPIRED_TIME);
    }
}
