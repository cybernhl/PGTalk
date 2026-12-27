package org.springblade.user.cache;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/12/08 11:32
 */
@Component
public class QrCodeCacheManger {

    private static final Long EXPIRED_TIME = 300L;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public void setLoginCode(String loginCode) {
        bladeStringRedis.setEx(RedisConstant.WEB_AUTH_CODE + loginCode, loginCode, EXPIRED_TIME);
    }

    public String getLoginCode(String loginCode) {
        return bladeStringRedis.get(RedisConstant.WEB_AUTH_CODE + loginCode);
    }

    public String getAuthLogin(String loginCode) {
        return bladeStringRedis.get("authLogin:" + loginCode);
    }

    public void setAuthLogin(String loginCode, long userId) {
        bladeStringRedis.set("authLogin:" + loginCode, userId + "");
    }

    public void deleteAuthLogin(String loginCode, String userId) {
        bladeStringRedis.del("authLogin:" + loginCode, "SyncMsgStatus:" + userId);
    }

    public String getScan(String loginCode) {
        return bladeStringRedis.get("scan:" + loginCode);
    }

    public void setScan(String loginCode) {
        bladeStringRedis.setEx("scan:" + loginCode, loginCode, EXPIRED_TIME);
    }

    public Integer getSyncMsgStatus(String userId) {
        return Func.toInt(bladeStringRedis.get("SyncMsgStatus:" + userId), 0);
    }

    public void setSyncMsgStatus(long userId, Integer status) {
        bladeStringRedis.setEx("SyncMsgStatus:" + userId, status + "", EXPIRED_TIME);
    }
}
