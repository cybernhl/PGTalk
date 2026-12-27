package org.springblade.im.common.tool.consant;

/**
 * @author Tyd
 * @date 2020/07/17 20:00
 */
public enum DeviceType {
	/**
	 * 移动端
	 */
	MOBILE(0,"移动端"),
	/**
	 * Web端
	 */
	WEB(1,"Web端");

	private final int value;
	private final String desc;

	public int getValue() {
		return value;
	}

	public String getDesc() {
		return desc;
	}

	DeviceType (int value, String desc) {
		this.value = value;
		this.desc = desc;
	}
}
