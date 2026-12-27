package org.springblade.im.common;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 直播状态
 *
 * @author Tyd
 * @date 2021/01/19 10:14
 */
@Getter
@AllArgsConstructor
public enum LiveStatus {

    FINISHED(0, "已结束"),
    LIVING(1, "正在直播");

    private final int status;

    private final String desc;

	private static Map<Integer, LiveStatus> cache = Maps.newHashMap();

	static {
		LiveStatus[] values = LiveStatus.values();
		Arrays.stream(values).forEach(item -> {
			cache.put(item.getStatus(), item);
		});
	}

	public static LiveStatus getEnumByCode(int code) {
		return cache.get(code);
	}
}
