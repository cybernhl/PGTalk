package org.springblade.im.finance.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 来源方式
 *
 * @author lgq
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum DestTypeEnum {

    GR(1, "个人"),
    QT(2, "群体"),
    QIT(3, "其他");

    private Integer code;
    private String value;


	private static Map<Integer, DestTypeEnum> cache = Maps.newHashMap();

	static {
		DestTypeEnum[] values = DestTypeEnum.values();
		Arrays.stream(values).forEach(item -> {
			cache.put(item.getCode(), item);
		});
	}

	public static DestTypeEnum getEnumByCode(int code) {
		return cache.get(code);
	}

}
