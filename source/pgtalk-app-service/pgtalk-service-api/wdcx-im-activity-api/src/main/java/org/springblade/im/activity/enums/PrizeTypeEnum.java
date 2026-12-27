package org.springblade.im.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 奖品类型
 *
 * @author Tyd
 * @date 2020/3/11 20:01
 */
@Getter
@AllArgsConstructor
public enum PrizeTypeEnum {

	生肖(0, "生肖"),
	红包(1, "红包"),
	点券(2, "点券"),
	过年红包(3, "过年红包"),
	;

	private Integer code;
	private String value;

	public static boolean isRedPackage(Integer code) {
		return 红包.code.equals(code) || 过年红包.code.equals(code);
	}
}
