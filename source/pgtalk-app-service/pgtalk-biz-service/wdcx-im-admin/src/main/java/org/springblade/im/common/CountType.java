package org.springblade.im.common;

/**
 * 统计类型
 *
 * @author Tyd
 * @date 2020/09/21 11:44
 */
public enum CountType {
	/**
	 * 每小时活跃用户
	 */
	PER_HOUR_LOGIN(0, "每小时活跃用户"),
	/**
	 * 每天活跃用户
	 */
	PER_DAY_LOGIN(1, "每天活跃用户"),
	/**
	 * 每天新增注册用户
	 */
	PER_DAY_REGISTER(2, "每天新增注册用户"),
	/**
	 * 每日新增商户
	 */
	PER_DAY_BUSINESS(3, "每日新增商户"),
	/**
	 * 在线用户
	 */
	ONLINE_USER(4, "在线用户");


	CountType(int value, String name) {
		this.value = value;
		this.name = name;
	}

	private final int value;

	private final String name;

	public int getValue() {
		return value;
	}

	public String getName() {
		return name;
	}

	public static CountType getCountType(Integer value) {
		CountType[] countTypes = values();
		for (CountType countType : countTypes) {
			if (countType.getValue() == value) {
				return countType;
			}
		}
		return null;
	}
}
