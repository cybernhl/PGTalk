package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态
 *
 * @author Tyd
 * @date 2021/09/18 10:55
 */
@Getter
@AllArgsConstructor
public enum LaLaMoveOrderStatus {

	ASSIGNING_DRIVER("等待司機接單"),
	ON_GOING("司機已接受訂單"),
	PICKED_UP("司機已接貨"),
	COMPLETED("訂單已成功交付"),
	CANCELED("用戶已取消訂單"),
	REJECTED("訂單被拒絕"),
	EXPIRED("訂單已過期"),
	CUSTOMER_SERVICE_CANCELED("外送服務公司取消訂單"),
	;

	private String desc;
}
