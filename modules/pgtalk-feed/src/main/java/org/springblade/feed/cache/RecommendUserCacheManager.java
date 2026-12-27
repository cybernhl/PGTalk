package org.springblade.feed.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 名人堂
 *
 * @author Tyd
 * @date 2021/01/19 11:28
 */
@Component
public class RecommendUserCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public static final String RECOMMEND_USER = "recommend_user:";

    /**
     * 弹框
     *
     * @return 是否记录
     */
    public boolean hasPopRecord(long userId) {
        String str = bladeStringRedis.get(RECOMMEND_USER + userId);
        if (Func.isBlank(str)) {
            return false;
        }
        int pop = Integer.parseInt(str);
        return pop == 1;
    }

    /**
     * 更新弹框
     *
     * @param userId 用户Id
     */
    public void updatePopRecord(Long userId) {
        bladeStringRedis.set(RECOMMEND_USER + userId, String.valueOf(1));
    }

}
