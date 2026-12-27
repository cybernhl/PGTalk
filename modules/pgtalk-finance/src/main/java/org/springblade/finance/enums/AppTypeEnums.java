package org.springblade.finance.enums;

/**
 * @author Tyd
 * @date 2021/06/24 17:34
 */
public enum AppTypeEnums {

	android(1),
	ios(2);

	private final int value;

	AppTypeEnums(int value) {
		this.value = value;
	}

	public int getValue() {
		return value;
	}
}
