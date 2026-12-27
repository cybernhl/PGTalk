package org.springblade.activity.cache;

import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2020/12/07 19:21
 */
@Component
public class ActivityCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String RED_ENVELOPE_ACTIVITY_REWARD = "RedEnvelopeActivityReward:";

    /**
     * 获取消费金额
     *
     * @author Tyd
     * @date 2020/6/3 16:54
     */
    public BigDecimal getConsumptionAmount(Long userId) {

        String moneyKey = "UserActivityConsumption";

        String result = bladeStringRedis.hGet(moneyKey, userId.toString());

        return StringUtils.isBlank(result) ? BigDecimal.ZERO : new BigDecimal(result);
    }

	/**
	 * 獲取紅包已發放金額
	 * @param activityId
	 * @return
	 */
	public Integer getRedEnvelopeActivityReward(Long activityId) {
		String result = bladeStringRedis.get(RED_ENVELOPE_ACTIVITY_REWARD + activityId);
		return Func.toInt(result, 0);
	}

	/**
	 * 更新紅包已發放金額
	 * @param activityId
	 * @return
	 */
	public Long updateRedEnvelopeActivityReward(Long activityId, Integer reward) {
		return bladeStringRedis.incrBy(RED_ENVELOPE_ACTIVITY_REWARD + activityId, reward);
	}
}
