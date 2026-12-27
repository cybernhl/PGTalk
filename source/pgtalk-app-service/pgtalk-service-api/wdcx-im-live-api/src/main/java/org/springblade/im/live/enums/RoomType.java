package org.springblade.im.live.enums;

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
public enum RoomType {

    common(0, "普通"),
    password(1, "密码"),
    pay(2, "付费"),
    buy(3,"直播带货"),
	ticket(4, "演唱會"),
	;

	private final int type;

	private final String desc;

	private static Map<Integer, RoomType> cache = Maps.newHashMap();

	static {
		RoomType[] values = RoomType.values();
		Arrays.stream(values).forEach(item -> {
			cache.put(item.getType(), item);
		});
	}

	public static RoomType getEnumByCode(int code) {
		return cache.get(code);
	}
}
