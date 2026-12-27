package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易状态
 *
 * @author Tyd
 * @date 2021/06/09 18:24
 */
@Getter
@AllArgsConstructor
public enum TradeState {

	/**
	 * 未支付
	 */
	NOT_PAY("待支付"),
	USER_PAYING("用戶支付中"),
	SUCCESS("支付成功"),
	PAY_ERROR("支付失败"),
	CLOSED("订单已关闭"),

	CHANGE("退款异常");

	private String message;



}
