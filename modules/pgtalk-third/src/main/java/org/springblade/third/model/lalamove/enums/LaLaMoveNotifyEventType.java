package org.springblade.third.model.lalamove.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通知事件
 *
 * @author Tyd
 * @date 2021/09/17 10:29
 */
@Getter
@AllArgsConstructor
public enum LaLaMoveNotifyEventType {

	ORDER_STATUS_CHANGED("订单状态变更"),
	ORDER_AMOUNT_CHANGED("订单金额变更"),
	WALLET_BALANCE_CHANGED("保证金变更"),
	ORDER_REPLACED("订单更换"),
	;

	private String eventType;
}
