package org.springblade.common.cache.live;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * 獎金池緩存
 *
 * @author Tyd
 * @date 2022-11-14 17:40
 */
@Component
public class LiveBonusPoolCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String LIVE_BONUS_POOL_MONEY = "LiveBonusPoolMoney";

	public BigDecimal getLiveBonusPoolMoney() {
		return Optional.ofNullable(bladeStringRedis.get(LIVE_BONUS_POOL_MONEY)).map(BigDecimal::new).orElse(BigDecimal.ZERO);
	}

	public Long incrLiveBonusPoolMoney(Long value) {
		return bladeStringRedis.incrBy(LIVE_BONUS_POOL_MONEY, value);
	}

	public void resetLiveBonusPoolMoney() {
		bladeStringRedis.set(LIVE_BONUS_POOL_MONEY, "0");
	}
}
