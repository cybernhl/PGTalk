package org.springblade.im.live.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 排行榜查询类型
 *
 * @author Tyd
 * @date 2021/05/06 15:49
 */
@Getter
@AllArgsConstructor
public enum LeaderboardSearchType {

	DAY(1), WEEK(2), MONTH(3);

	final int code;

	private static Map<Integer, LeaderboardSearchType> cache = Maps.newHashMap();

	static {
		LeaderboardSearchType[] values = LeaderboardSearchType.values();
		Arrays.stream(values).forEach(leaderboardSearchType -> {
			cache.put(leaderboardSearchType.code, leaderboardSearchType);
		});
	}

	public static LeaderboardSearchType getEnumByCode(int code) {
		return cache.get(code);
	}
}
