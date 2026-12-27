package org.springblade.creditcard.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易類型
 *
 * @author Tyd
 * @date 2021/10/28 14:19
 */
@Getter
@AllArgsConstructor
public enum TradeType {

	取消授权(0), 授权(1), 消费(2), 退款(3);

	final int code;
}
