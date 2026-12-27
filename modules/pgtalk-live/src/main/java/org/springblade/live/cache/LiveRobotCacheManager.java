package org.springblade.live.cache;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 直播機器人缓存类
 *
 * @author Tyd
 * @date 2021/01/19 11:28
 */
@Slf4j
@Component
public class LiveRobotCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String LIVE_ROBOT_ACTOR = "Live_Robot_Actor:";

	public static final String LIVE_ROBOT_USER = "Live_Robot_User:";

	public void saveLiveRobotActor(Long anchorId, List<Long> userIds) {
		if (userIds.size() > 0) {
			String[] arrays = userIds.stream().map(userId -> userId + "").toArray(String[]::new);
			String key = LIVE_ROBOT_ACTOR + anchorId;
			bladeStringRedis.sAdd(key, arrays);
			bladeStringRedis.expire(key, TimeUnit.DAYS.toSeconds(24));
		}
	}

	public void deleteLiveRobotActor(Long anchorId) {
		bladeStringRedis.del(LIVE_ROBOT_ACTOR + anchorId);
	}

	public boolean isRobotActor(Long anchorId, Long member) {
		return bladeStringRedis.sIsMember(LIVE_ROBOT_ACTOR + anchorId, member.toString());
	}

	public void saveLiveRobotUser(Long anchorId, String[] userIds) {
		if (userIds.length > 0) {
			String key = LIVE_ROBOT_USER + anchorId;
			bladeStringRedis.sAdd(key, userIds);
			bladeStringRedis.expire(key, TimeUnit.DAYS.toSeconds(24));
		}
	}

	public void deleteLiveRobotUser(Long anchorId) {
		bladeStringRedis.del(LIVE_ROBOT_USER + anchorId);
	}

	public void deleteLiveRobotUser(Long anchorId, Long userId) {
		bladeStringRedis.sRem(LIVE_ROBOT_USER + anchorId, userId.toString());
	}

	public Set<Long> getLiveRobotUserAll(List<Long> anchorIds) {
		List<String> list = anchorIds.stream().map(item -> LIVE_ROBOT_USER + item).collect(Collectors.toList());
		Set<String> set = bladeStringRedis.getSetOps().union(list);
		if (Func.isEmpty(set)) {
			return new HashSet<>();
		}
		return set.parallelStream().map(Func::toLong).collect(Collectors.toSet());
	}
}
