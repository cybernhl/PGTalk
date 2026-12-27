package org.springblade.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.utils.Func;

import java.util.Arrays;

/**
 * Line支付订单状态
 *
 * @author Tyd
 * @date 2021/07/15 16:16
 */
@Getter
@AllArgsConstructor
public enum LinePayPaymentStatus {

	授權尚未完成("0000"),
	授權完成("0110"),
	交易已被用戶取消("0121"),
	付款失敗("0122"),
	付款成功("0123"),
	此商家不存在("1104"),
	此商家處於無法使用LINEPay的狀態("1105"),
	內部錯誤("9000"),
	;

	private String code;

	public static LinePayPaymentStatus acquireByCode(String code) {
	    return Arrays.stream(values()).filter(v -> Func.equals(v.code, code)).findFirst()
	            .orElse(null);
	}

}
