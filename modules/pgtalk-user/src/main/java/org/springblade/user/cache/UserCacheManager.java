package org.springblade.user.cache;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author Tyd
 * @date 2020/12/07 20:00
 */
@Component
@Slf4j
public class UserCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private BladeRedis bladeRedis;

    public List<Object> batchGetCacheUser(List<String> userIdList) {
        return bladeRedis.mGet(userIdList);
    }

    public void updateGeo(long userId, Double longitude, Double latitude) {
		bladeStringRedis
			.getRedisTemplate()
			.opsForGeo().add("user_geo", new Point(longitude, latitude), String.valueOf(userId));
    }

    public List<Long> getUserGeo(long userId, Double longitude, Double latitude) {
		GeoResults<RedisGeoCommands.GeoLocation<String>> businessGeo = bladeStringRedis
			.getRedisTemplate()
			.opsForGeo()
			.radius("user_geo", new Circle(new Point(longitude, latitude), new Distance(10d, Metrics.KILOMETERS)), RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs().includeDistance());
		List<Long> memberIds = new ArrayList<Long>();
		for (GeoResult<RedisGeoCommands.GeoLocation<String>> geoResult : businessGeo.getContent()) {
			memberIds.add(Long.parseLong(geoResult.getContent().getName()));
		}
		return memberIds;
    }

    public List<GeoResult<RedisGeoCommands.GeoLocation<String>>> getUserGeo(Double longitude, Double latitude) {
		GeoResults<RedisGeoCommands.GeoLocation<String>> userGeo = bladeStringRedis
			.getRedisTemplate()
			.opsForGeo()
			.radius("user_geo", new Circle(new Point(longitude, latitude), new Distance(5d, Metrics.MILES)), RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs().includeDistance());
		return userGeo.getContent();
    }

    public void addUserGeo(long userId, Double longitude, Double latitude) {
		bladeStringRedis
			.getRedisTemplate()
			.opsForGeo().add("user_geo", new Point(longitude, latitude), String.valueOf(userId));
    }

    public String getLoginInfo(String userId, Integer device) {
        String cacheKey = userId + "_" + device;
        String oldDevice = bladeStringRedis.hGet(RedisConstant.LOGIN_INFO, cacheKey);
        return StringUtils.isNotBlank(oldDevice) ? oldDevice : "";
    }

    public void deleteLoginInfo(String userId, Integer device) {
        String cacheKey = userId + "_" + device;
        bladeStringRedis.hDel(RedisConstant.LOGIN_INFO, cacheKey);
    }

    public void addLoginInfo(String userId, int device, String uuid) {
        String cacheKey = userId + "_" + device;
        bladeStringRedis.hSet(RedisConstant.LOGIN_INFO, cacheKey, uuid);
    }

    public boolean setUserLoginDeviceInfo(Integer device, String userId) {
        String cacheUserKey = "";
        if (device == IMConstants.DEV_ANDROID || device == IMConstants.DEV_IOS) {
            cacheUserKey = "userLogin:" + userId + "|app";
        } else if (device == IMConstants.DEV_WEB) {
            cacheUserKey = "userLogin:" + userId + "|web";
        }
        if (StringUtils.isBlank(cacheUserKey)) {
            return false;
        }
        while (bladeStringRedis.exists(cacheUserKey)) {
            // 同种类型设备限制中
        }
        bladeStringRedis.set(cacheUserKey, device.toString());
        bladeStringRedis.expire(cacheUserKey, 3);
        return true;
    }

    /**
     * 登录统计
     *
     * @author Tyd
     * @date 2020-09-07 14:19
     */
    public void loginCount(String userId) {
        Date now = DateUtils.now();

        String hour = DateUtils.format(now, "yyyyMMdd:HH");

        String loginCountHourKey = RedisConstant.getLoginCountHourKey(hour);

        bladeStringRedis.getRedisTemplate().opsForValue().setBit(loginCountHourKey, Long.parseLong(userId), true);

        String dey = DateUtils.format(now, "yyyyMMdd");

        String loginCountDayKey = RedisConstant.getLoginCountDayKey(dey);

        bladeStringRedis.getRedisTemplate().opsForValue().setBit(loginCountDayKey, Long.parseLong(userId), true);
    }

    public int getUserPayErrCount(String userStr) {
        String result = bladeStringRedis.get(RedisConstant.PAY_PWD_ERROR_COUNT + userStr);
        if (StringUtils.isBlank(result)) {
            return 0;
        }
        return Integer.parseInt(result);
    }

    public void deleteUserPayErrCount(String userStr) {
        bladeStringRedis.del(RedisConstant.PAY_PWD_ERROR_COUNT + userStr);
    }

    public void increaseUserPayErrCount(String userStr) {
        String key = RedisConstant.PAY_PWD_ERROR_COUNT + userStr;
		bladeStringRedis.incr(key);
        if (bladeStringRedis.exists(key)) {
            bladeStringRedis.expire(key, (int) TimeUnit.HOURS.toSeconds(24L));
        }
    }

    public int getUserLoginErrCount(String userStr) {
        String result = bladeStringRedis.get(RedisConstant.LOGIN_PWD_ERROR_COUNT + userStr);
        if (StringUtils.isBlank(result)) {
            return 0;
        }
        return Integer.parseInt(result);
    }

    public void deleteUserLoginErrCount(String userStr) {
        bladeStringRedis.del(RedisConstant.LOGIN_PWD_ERROR_COUNT + userStr);
    }

    public void increaseUserLoginErrCount(String userStr) {
        String key = RedisConstant.LOGIN_PWD_ERROR_COUNT + userStr;
        bladeStringRedis.incr(key);
        if (bladeStringRedis.exists(key)) {
            bladeStringRedis.expire(key, (int) TimeUnit.HOURS.toSeconds(1L));
        }
    }
}
