package org.springblade.live.cache;

import com.alibaba.nacos.shaded.com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.NumberUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.live.config.live.LiveConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 直播缓存类
 *
 * @author Tyd
 * @date 2021/01/19 11:28
 */
@Slf4j
@Component
public class LiveCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private LiveConfig liveConfig;

	public static final String LIVE_VIEWER = "live_viewer:";
	public static final String LIVE_VIEWER_TOTAL = "live_viewer_total:";
	public static final String LAST_LIVE_RECORD = "lastLiveRecord:";
	public static final String LIVE_LIFE_TEXT = "live_life_text";
	public static final String LIVE_ACHIEVEMENT = "achievement_value:";
	public static final String LIVE_QUIT_VIEWER = "live_quit_viewer:";
	public static final String LIVE_ACHIEVEMENT_AWARD = "achievement_value_award";

	/**
	 * 魔法值
	 */
	public static final Long MIN = 1_000_000_000_000L;

	public static final Long MAX = 9_000_000_000_000L;

	public static final Long MAX_TIME = 9_999_999_999L;

	public Double getAudienceScore(Integer userRole) {
		String score = "0." + userRole + (MAX_TIME - (System.currentTimeMillis() / 1000));
		return Double.parseDouble(score);
	}

	/**
	 * 添加观众
	 */
	public void addViewer(Long liveId, Long userId, Integer userRole, boolean join) {
		Double result = getScore(liveId, userId);
		if (result == null) {
			bladeStringRedis.zAdd(LIVE_VIEWER + liveId, String.valueOf(userId), getAudienceScore(userRole));
		} else {
			if (!join && result > 0) {
				bladeStringRedis.zAdd(LIVE_VIEWER + liveId, String.valueOf(userId), -result);
			}
			if (join && result < 0) {
				bladeStringRedis.zAdd(LIVE_VIEWER + liveId, String.valueOf(userId), NumberUtils.round(-result) + getAudienceScore(userRole));
			}
		}
		bladeStringRedis.expire(LIVE_VIEWER + liveId, TimeUnit.DAYS.toSeconds(24));
	}

	/**
	 * 修改观众
	 */
	public void updateViewer(Long liveId, Long userId, Double score) {
		bladeStringRedis.zIncrBy(LIVE_VIEWER + liveId, String.valueOf(userId), score);
	}

	public boolean isViewer (long liveId,long userId) {
		Double rank = getScore(liveId, userId);
		if (rank == null) {
			return false;
		}
		if (rank < 0) {
			return false;
		}
		return true;
	}

	/**
	 * 是否进入过直播间
	 * @param liveId
	 * @param userId
	 * @return
	 */
	public boolean isEnterRoom (long liveId,long userId) {
		Double rank = getScore(liveId, userId);
		if (rank == null) {
			return false;
		}
		return true;
	}

	/**
	 * 删除所有
	 */
	public void deleteAllViewer(Long liveId) {
		bladeStringRedis.del(LIVE_VIEWER + liveId);
	}

	/**
	 * 观众总数
	 */
	public Long getTotalViewerCount(Long liveId) {
		return bladeStringRedis.getZSetOps().size(LIVE_VIEWER + liveId);
	}

	/**
	 * 在線观众总数
	 */
	public Long getTotalOnlineViewerCount(Long liveId) {
		return bladeStringRedis.zCount(LIVE_VIEWER + liveId, 0, MAX);
	}

	/**
	 * 在线观众列表
	 */
	public Set<ZSetOperations.TypedTuple<String>> getOnlineViewer(Long liveId, int offset, int limit) {
		return bladeStringRedis.getZSetOps().reverseRangeByScoreWithScores(LIVE_VIEWER + liveId, 0, MAX, offset, limit);
	}

	public Double getScore(Long liveId, long userId) {
		return bladeStringRedis.getZSetOps().score(LIVE_VIEWER + liveId, String.valueOf(userId));
	}

	public void addTotalOnline(Long liveId, long userId) {
		Long rank = bladeStringRedis.getZSetOps().rank(LIVE_VIEWER + liveId, String.valueOf(userId));
		if (rank == null) {
			bladeStringRedis.getZSetOps().incrementScore(LIVE_VIEWER_TOTAL, liveId + "", 1);
		}
	}

	public void deleteTotalOnline(Long liveId) {
		bladeStringRedis.getZSetOps().remove(LIVE_VIEWER_TOTAL, liveId + "");
	}

	public Set<String> getTotalOnline() {
		return bladeStringRedis.getZSetOps().rangeByScore(LIVE_VIEWER_TOTAL, 0, Integer.MAX_VALUE);
	}

	public Set<String> getTotalOnline(Integer limit) {
		return bladeStringRedis.getZSetOps().rangeByScore(LIVE_VIEWER_TOTAL, 0, MAX, 1, limit);
	}

	public Map<String, Double> getOnlineUser() {
		Set<ZSetOperations.TypedTuple<String>> reverseRangeWithScores = bladeStringRedis.getZSetOps().reverseRangeWithScores(LIVE_VIEWER_TOTAL, 0, -1);
		Map<String, Double> resultMap = new HashMap<>();
		for (ZSetOperations.TypedTuple<String> typedTuple : reverseRangeWithScores) {
			String value = typedTuple.getValue();
			Double score = typedTuple.getScore();
			resultMap.put(value, score);
		}
		return resultMap;
	}

	public void setLastLiveRecord(Long anchorId, Long lastLiveRecordId) {
		bladeStringRedis.setEx(LAST_LIVE_RECORD + anchorId, lastLiveRecordId + "", TimeUnit.DAYS.toSeconds(7));
	}

	public Long getLastLiveRecord(Long anchorId) {
		String value = bladeStringRedis.get(LAST_LIVE_RECORD + anchorId);
		if (Func.isNotBlank(value)) {
			return Long.parseLong(value);
		}
		return 0L;
	}

	/**
	 * 直播发朋友圈文字
	 *
	 * @return 文字描述
	 */
	public String getLiveLifeText(String defaultText) {
		String value = bladeStringRedis.get(LIVE_LIFE_TEXT);
		if (Func.isBlank(value)) {
			value = defaultText;
			bladeStringRedis.set(LIVE_LIFE_TEXT, value);
		}
		return value;
	}

	/**
	 * 更新成就值
	 */
	public void createAchievementValue(long userId, int type, Long value) {
		bladeStringRedis.hSet(LIVE_ACHIEVEMENT + userId, Func.toStr(type), Func.toStr(value));
		bladeStringRedis.expire(LIVE_ACHIEVEMENT + userId, Duration.ofDays(1));
	}

	/**
	 * 更新成就值
	 */
	public void updateAchievementValue(long userId,int type, Long value) {
		bladeStringRedis.hIncrBy(LIVE_ACHIEVEMENT + userId, Func.toStr(type), value);
	}

	/**
	 * 更新成就值
	 */
	public void batchUpdateAchievementValue(Map<String, Integer> valueMap) {
		bladeStringRedis.hMset(LIVE_ACHIEVEMENT_AWARD, Maps.transformValues(valueMap, Func::toStr));
	}

	/**
	 * 獲取成就值 0 觀眾進出、禮物打賞成就 1 連續開播獎勵成就 2 初始成就
	 * @param userId
	 * @return
	 */
	public Long getAchievementValue (Long userId) {
		List<String> hashKeyList = new ArrayList<>();
		hashKeyList.add("0");
		hashKeyList.add("2");
		List<String> valueList = bladeStringRedis.hmGet(LIVE_ACHIEVEMENT + userId, hashKeyList);
		Long totalCount = valueList.stream().filter(Func::isNotBlank).mapToLong(Func::toLong).sum();
		totalCount += liveConfig.getInitValue();
		totalCount += Optional.ofNullable(bladeStringRedis.hGet(LIVE_ACHIEVEMENT_AWARD, userId.toString())).map(Func::toInt).orElse(0);
		return totalCount;
	}

	public void deleteAchievementValueAward () {
		bladeStringRedis.del(LIVE_ACHIEVEMENT_AWARD);
	}


	/**
	 * 添加退出過直播观众
	 */
	public void addQuitViewer(Long liveId, Long userId) {
		bladeStringRedis.sAdd(LIVE_QUIT_VIEWER + liveId, String.valueOf(userId));
		bladeStringRedis.expire(LIVE_QUIT_VIEWER + liveId, TimeUnit.DAYS.toSeconds(24));
	}

	/**
	 * 是否退出过直播间
	 * @param liveId
	 * @param userId
	 * @return
	 */
	public boolean isQuitRoom(long liveId,long userId) {
		return bladeStringRedis.sIsMember(LIVE_QUIT_VIEWER + liveId, String.valueOf(userId));
	}

	public void deleteQuitRoomViewer(Long liveId) {
		bladeStringRedis.del(LIVE_QUIT_VIEWER + liveId);
	}
}
