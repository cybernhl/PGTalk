package org.springblade.im.common;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 主播状态
 *
 * @author Tyd
 * @date 2021/01/19 10:14
 */
@Getter
@AllArgsConstructor
public enum UserStatus {

    NORMAL(1, "正常"), DISABLED(0, "禁播");

    private final int status;

    private final String desc;

	private static Map<Integer, UserStatus> cache = Maps.newHashMap();

	static {
		UserStatus[] values = UserStatus.values();
		Arrays.stream(values).forEach(item -> {
			cache.put(item.getStatus(), item);
		});
	}

	public static UserStatus getEnumByCode(int code) {
		return cache.get(code);
	}

}
