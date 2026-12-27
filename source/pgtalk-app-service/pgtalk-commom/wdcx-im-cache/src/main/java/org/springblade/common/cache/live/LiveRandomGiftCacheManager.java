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
public class LiveRandomGiftCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String LIVE_RANDOM_GIFT_PRIZE_LOTTERY_RECORD = "LiveRandomGiftPrizeLotteryRecord:";

	public Map<Long, Integer> getAllLiveRandomGiftPrizeLotteryRecord(Long giftId) {
		Map<String, String> all = bladeStringRedis.hGetAll(LIVE_RANDOM_GIFT_PRIZE_LOTTERY_RECORD + giftId);
		Map<Long, Integer> result = new HashMap<>(all.size());
		all.forEach((key, value) -> {
			result.put(Func.toLong(key), Func.toInt(value));
		});
		return result;
	}

	public void saveLiveRandomGiftPrizeLotteryRecord(Long giftId, Long prizeId) {
		bladeStringRedis.hIncrBy(LIVE_RANDOM_GIFT_PRIZE_LOTTERY_RECORD + giftId, prizeId.toString(), 1);
	}

	public void delLiveRandomGiftPrizeLotteryRecord(Long giftId) {
		bladeStringRedis.del(LIVE_RANDOM_GIFT_PRIZE_LOTTERY_RECORD + giftId);
	}
}
