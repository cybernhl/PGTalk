package org.springblade.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 紅包類型
 */
@Getter
@AllArgsConstructor
public enum DestTypeEnums {
	個人紅包(1),
	群組紅包(2);

	private int code;
}
