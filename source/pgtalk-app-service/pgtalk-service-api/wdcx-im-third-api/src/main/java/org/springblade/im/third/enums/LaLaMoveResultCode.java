package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.api.IResultCode;

/**
 * 支付状态订单
 *
 * @author Tyd
 * @date 2020-08-21 15:01
 */
@Getter
@AllArgsConstructor
public enum LaLaMoveResultCode implements IResultCode {

	ERR_PRICE_MISMATCH(700, "訂單價格變更,請重新支付"),
	ERR_INSUFFICIENT_CREDIT(701, "信用不足,请充值钱包"),
	ERR_OUT_OF_SERVICE_AREA(702, "超出服務範圍"),
	ORDER_STATUS_HAS_CHANGED(703, "訂單狀態變更,無法添加優先費"),
	OTHER_ERROR(704, "其他錯誤"),
	;


    private int code;

    private String message;

}
