package org.springblade.im.common;

/**
 * @author Tyd
 * @date 2021/09/13 15:57
 */
public enum CheckoutType {

	独立结算(0), 统一结算(1);

	public final int value;

	CheckoutType(int value) {
		this.value = value;
	}
}
