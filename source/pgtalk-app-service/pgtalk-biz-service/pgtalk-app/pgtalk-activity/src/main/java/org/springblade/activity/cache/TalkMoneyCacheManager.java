package org.springblade.activity.cache;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * TalkMoney
 *
 * @author Tyd
 * @date 2021-05-08 9:25
 */
@Component
public class TalkMoneyCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;


	public Set<String> getTalkMoneyActivityList(Long userId, Integer activityType) {
		String key = RedisConstant.getTalkMoneyActivityKey(userId, activityType);
		return bladeStringRedis.sMembers(key);
	}

	public void addActivityUser(Long userId, Integer activityType, Long activityUserId) {
		String key = RedisConstant.getTalkMoneyActivityKey(userId, activityType);
		Boolean exists = bladeStringRedis.exists(key);
		bladeStringRedis.sAdd(key, activityUserId.toString());
		if (!exists) {
			bladeStringRedis.expireAt(key, DateUtils.getBeforeDayZeroTime(-1));
		}
	}

	public void removeActivity(Long userId, Integer activityType) {
		String key = RedisConstant.getTalkMoneyActivityKey(userId, activityType);
		bladeStringRedis.del(key);
	}

	public String getActivityPopup(Long userId) {
		String key = "TalkMoneyActivityDoNotDisturb";
		return bladeStringRedis.hGet(key, userId.toString());
	}

	public void setActivityPopup(Long userId) {
		String key = "TalkMoneyActivityDoNotDisturb";
		bladeStringRedis.hSet(key, userId.toString(), "true");
	}

	public String getActivityLimit(Long userId) {
		String key = "TalkMoneyActivityLimit";
		return bladeStringRedis.hGet(key, userId.toString());
	}

	public void setActivityLimit(Long userId) {
		String key = "TalkMoneyActivityLimit";
		Boolean exists = bladeStringRedis.exists(key);
		bladeStringRedis.hSet(key, userId.toString(), "true");
		if (!exists) {
			bladeStringRedis.expireAt(key, DateUtils.getBeforeDayZeroTime(-1));
		}
	}

	public Set<String> getTalkMoneyChatReadList(Long userId) {
		String key = "TalkMoneyActivityRead:" + userId;
		return bladeStringRedis.sMembers(key);
	}

	public void addTalkMoneyChatRead(Long userId, Long activityUserId) {
		String key = "TalkMoneyActivityRead:" + userId;
		Boolean exists = bladeStringRedis.exists(key);
		bladeStringRedis.sAdd(key, activityUserId.toString());
		if (!exists) {
			bladeStringRedis.expireAt(key, DateUtils.getBeforeDayZeroTime(-1));
		}
	}
}
