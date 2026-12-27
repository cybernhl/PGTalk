package org.springblade.user.cache;

import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.user.entity.UserSetting;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/12/07 18:01
 */
@Component
public class UserSettingCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public UserSetting getUserSetting(long userId) {
        String cacheKey = "userSetting:" + userId;
        String settingJson = bladeStringRedis.get(cacheKey);
        if (StringUtils.isNotBlank(settingJson)) {
            return JSON.parseObject(settingJson, UserSetting.class);
        }
        return null;
    }

    public void cacheUserSetting(long userId, UserSetting userSetting) {
        String cacheKey = "userSetting:" + userId;
        bladeStringRedis.setEx(cacheKey, JSON.toJSONString(userSetting), 3600L);
    }

    public void clearCacheUserSetting(long userId) {
        String cacheKey = "userSetting:" + userId;
        bladeStringRedis.del(cacheKey);
    }


}
