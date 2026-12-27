package org.springblade.group.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/12/08 9:57
 */
@Component
public class RobotCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public void cleanRobotCache(long groupId, int cacheRobot) {
        bladeStringRedis.hSet("group_robots", groupId + "", cacheRobot + "");
    }
}
