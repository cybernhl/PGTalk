package org.springblade.live.cache;

import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.live.model.vo.StartLiveInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 主播緩存
 *
 * @author Tyd
 * @date 2022-11-08 9:03
 */
@Component
public class LiveAnchorCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public StartLiveInfoVO getLiveAnchorRecord(Long anchorId) {
		return JsonUtil.readValue(Func.toStr(bladeStringRedis.get(RedisConstant.LIVE_ANCHOR + anchorId), ""), StartLiveInfoVO.class);
	}

	public void saveLiveAnchorRecord(Long anchorId, StartLiveInfoVO startLiveInfoVO) {
		bladeStringRedis.set(RedisConstant.LIVE_ANCHOR + anchorId, Func.toJson(startLiveInfoVO));
	}

	public void delLiveAnchorRecord(Long anchorId) {
		bladeStringRedis.del(RedisConstant.LIVE_ANCHOR + anchorId);
	}

}
