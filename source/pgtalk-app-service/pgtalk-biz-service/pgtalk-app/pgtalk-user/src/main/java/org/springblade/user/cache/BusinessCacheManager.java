package org.springblade.user.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 商家缓存
 *
 * @author Tyd
 * @date 2021/05/18 18:50
 */
@Component
public class BusinessCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	private static final String BUSINESS_TYPE = "Business_Type";


	public List<Long> getBusinessGeoMember(Double longitude, Double latitude, Double distance) {
		GeoResults<RedisGeoCommands.GeoLocation<String>> businessGeo = bladeStringRedis
			.getRedisTemplate()
			.opsForGeo()
			.radius("business_geo", new Circle(new Point(longitude, latitude), new Distance(distance, Metrics.KILOMETERS)), RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs().includeDistance());
		List<Long> memberIds = new ArrayList<Long>();
		for (GeoResult<RedisGeoCommands.GeoLocation<String>> geoResult : businessGeo.getContent()) {
			memberIds.add(Long.parseLong(geoResult.getContent().getName()));
		}
		return memberIds;
	}

	public List<Long> getBusinessGeoMember(Double longitude, Double latitude) {
		return getBusinessGeoMember(longitude, latitude, 20D);
	}


	public void deleteBusinessGeo() {
		bladeStringRedis.del("business_geo");
	}

	public void addBusinessGeo(long userId, Double longitude, Double latitude) {
		bladeStringRedis
			.getRedisTemplate()
			.opsForGeo().add("business_geo", new Point(longitude, latitude), String.valueOf(userId));
	}

	public Map<String, String> getBusinessTypeMap() {
		return bladeStringRedis.hGetAll(BUSINESS_TYPE);
	}

	public void cacheBusinessTypeMap(Map<String, String> typeMap) {
		Boolean exists = bladeStringRedis.exists(BUSINESS_TYPE);
		bladeStringRedis.hMset(BUSINESS_TYPE, typeMap);
		if (!exists) {
			bladeStringRedis.expireAt(BUSINESS_TYPE, DateUtils.getBeforeDayZeroTime(-1));
		}
	}
}
