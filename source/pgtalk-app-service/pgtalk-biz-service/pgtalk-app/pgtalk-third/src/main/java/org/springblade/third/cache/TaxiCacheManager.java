package org.springblade.third.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Date;
import java.util.List;

/**
 * 大車隊緩存
 *
 * @author Tyd
 * @date 2021/12/08 15:45
 */
@Component
public class TaxiCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String TAXI_AUTH_ACCESS_TOKEN = "TaxiAuthAccessToken:";

	public static final String TAXI_SERVICE_AREA = "TaxiServiceArea:";

	public static final String TAXI_SEARCH_CAR = "TaxiSearchCar";

	public static final String DEFAULT_QUERY_TAXI = "DefaultQueryTaxi";

	public static String getTaxiAuthAccessTokenKey(Long userId) {
		return TAXI_AUTH_ACCESS_TOKEN + userId;
	}

	public void addAccessToken(Long userId, String accessToken, Date expireTime) {
		String accessTokenKey = getTaxiAuthAccessTokenKey(userId);
		bladeStringRedis.set(accessTokenKey, accessToken);
		bladeStringRedis.expireAt(accessTokenKey, expireTime);
	}

	public String getAccessToken(Long userId) {
		String accessTokenKey = getTaxiAuthAccessTokenKey(userId);
		return bladeStringRedis.get(accessTokenKey);
	}

	public void cacheServiceArea(Integer srvType, List<String> areaList) {
		String serviceAreaKey = TAXI_SERVICE_AREA + srvType;
		bladeStringRedis.lPush(serviceAreaKey, areaList.toArray(new String[0]));
		bladeStringRedis.expire(serviceAreaKey, Duration.ofHours(4));
	}

	public List<String> getServiceArea(Integer srvType) {
		String serviceAreaKey = TAXI_SERVICE_AREA + srvType;
		return bladeStringRedis.lRange(serviceAreaKey, 0, -1);
	}

	public Integer getTaxiSearchCar() {
		return Func.toInt(bladeStringRedis.get(TAXI_SEARCH_CAR), 5);
	}

	public void updateTaxiSearchCar(int second) {
		bladeStringRedis.set(TAXI_SEARCH_CAR, Func.toStr(second));
	}

	public Integer getDefaultQueryTaxi() {
		return Func.toInt(bladeStringRedis.get(DEFAULT_QUERY_TAXI), 5);
	}

	public void updateDefaultQueryTaxi(int second) {
		bladeStringRedis.set(DEFAULT_QUERY_TAXI, Func.toStr(second));
	}
}
