package org.springblade.creditcard.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 信用卡类型
 *
 * @author Tyd
 * @date 2021/08/16 16:08
 */
@Getter
@AllArgsConstructor
public enum CreditCardType {

	ctcb("中国信托"),
	sinopac("永丰"),
	PiPay("PiPay"),
	;

	private String value;
}
