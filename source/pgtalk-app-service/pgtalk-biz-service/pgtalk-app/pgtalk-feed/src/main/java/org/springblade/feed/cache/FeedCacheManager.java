package org.springblade.feed.cache;

import com.google.common.collect.Sets;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 朋友圈
 *
 * @author Tyd
 * @date 2021/01/19 11:28
 */
@Component
public class FeedCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String LIFE_RANDOM = "LifeRandom:";

	public static final String LIFE_VIEW_LEADER_BOARD = "lifeViewLeaderboard:";

	public String getLifeRandomKey(Long userId) {
		return LIFE_RANDOM + userId;
	}

	public void setLifeRandom(Long userId, Set<Long> feedIds) {
		String key = getLifeRandomKey(userId);
		boolean flag = false;
		if (!bladeStringRedis.exists(key)) {
			flag = true;
		}
		bladeStringRedis.set(key, Func.join(feedIds));
		if (flag) {
			bladeStringRedis.expire(key, TimeUnit.MINUTES.toSeconds(10));
		}
	}

	public Set<Long> getLifeRandom(Long userId) {
		String key = getLifeRandomKey(userId);
		String feedIds = bladeStringRedis.get(key);
		if (Func.isBlank(feedIds)) {
			return Sets.newHashSet();
		}
		return Sets.newHashSet(Func.toLongList(feedIds));
	}

	public void deleteLifeRandom(Long userId) {
		String key = getLifeRandomKey(userId);
		bladeStringRedis.del(key);
	}

	public void updateLifeViewer(Long feedId, Long second) {
		String key = LIFE_VIEW_LEADER_BOARD;
		bladeStringRedis.zIncrBy(key, feedId.toString(), 1);
		bladeStringRedis.expire(key, second);
	}

	public Double getScore(Long feedId) {
		return bladeStringRedis.zScore(LIFE_VIEW_LEADER_BOARD, feedId.toString());
	}
}
