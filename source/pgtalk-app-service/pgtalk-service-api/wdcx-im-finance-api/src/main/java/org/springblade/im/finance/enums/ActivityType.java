package org.springblade.im.finance.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 活动类型
 *
 * @author Tyd
 * @date 2021/05/07 16:57
 */
@Getter
@AllArgsConstructor
public enum ActivityType {

	好友通讯(0, "好友通訊"), Life关注(1, "Life追蹤"), Life发文(2, "Life發文"), 站内交友(3, "站內交友"), 消费满额返利(4, "消費滿額返利");

	private int code;

	private String value;

	private static Map<Integer, ActivityType> cache = Maps.newHashMap();

	static {
		ActivityType[] values = ActivityType.values();
		Arrays.stream(values).forEach(item -> {
			cache.put(item.code, item);
		});
	}

	public static ActivityType getEnumByCode(int code) {
		return cache.get(code);
	}

	public static boolean isTalk(int code) {
		return code == 好友通讯.getCode();
	}
}
