package org.springblade.common.cache.live;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 直播粉丝
 *
 * @author Tyd
 * @date 2021/04/06 9:49
 */
@Component
public class LiveFansCacheManger {

    @Autowired
    private BladeStringRedis bladeStringRedis;

    private String getLiveFansCacheKey(Long anchorId) {
        return RedisConstant.LIVE_FANS + anchorId;
    }

    public boolean isCacheExists(Long anchorId) {
        String liveFansCacheKey = getLiveFansCacheKey(anchorId);
        return bladeStringRedis.exists(liveFansCacheKey);
    }

    public Set<String> getLiveFansSet(Long anchorId) {
        String liveFansCacheKey = getLiveFansCacheKey(anchorId);
        return bladeStringRedis.sMembers(liveFansCacheKey);
    }

    public void addLiveFans(Long anchorId, Long fansUserId) {
        String liveFansCacheKey = getLiveFansCacheKey(anchorId);
        bladeStringRedis.sAdd(liveFansCacheKey, fansUserId.toString());
    }

    public void removeLiveFans(Long anchorId, Long fansUserId) {
        String liveFansCacheKey = getLiveFansCacheKey(anchorId);
        bladeStringRedis.sRem(liveFansCacheKey, fansUserId.toString());
    }

    public void addLiveFans(Long anchorId, String...fansUserId) {
        String liveFansCacheKey = getLiveFansCacheKey(anchorId);
        bladeStringRedis.sAdd(liveFansCacheKey, fansUserId);
    }
}
