package org.springblade.common.cache.live;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 隨機禮物緩存
 *
 * @author Tyd
 * @date 2022-11-08 9:42
 */
@Component
public class LiveActivityGiftCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String LIVE_ACTIVITY_GIFT_PRIZE_LOTTERY_RECORD = "LiveActivityGiftPrizeLotteryRecord:";

	public Map<Long, Integer> getAllLiveActivityGiftPrizeLotteryRecord(Long giftId) {
		Map<String, String> all = bladeStringRedis.hGetAll(LIVE_ACTIVITY_GIFT_PRIZE_LOTTERY_RECORD + giftId);
		Map<Long, Integer> result = new HashMap<>(all.size());
		all.forEach((key, value) -> {
			result.put(Func.toLong(key), Func.toInt(value));
		});
		return result;
	}

	public void saveLiveActivityGiftPrizeLotteryRecord(Long giftId, Long prizeId) {
		bladeStringRedis.hIncrBy(LIVE_ACTIVITY_GIFT_PRIZE_LOTTERY_RECORD + giftId, prizeId.toString(), 1);
	}

	public void delLiveActivityGiftPrizeLotteryRecord(Long giftId) {
		bladeStringRedis.del(LIVE_ACTIVITY_GIFT_PRIZE_LOTTERY_RECORD + giftId);
	}
}
