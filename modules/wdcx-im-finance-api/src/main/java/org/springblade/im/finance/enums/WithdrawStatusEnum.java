package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 提现状态
 *
 * @author Tyd
 * @date 2020-07-16 15:03
 */
@Getter
@AllArgsConstructor
public enum WithdrawStatusEnum {

	待审核(0, "待审核"),
	结帐中(1, "结帐中"),
	已完成(2, "已完成"),
	已取消(3, "已取消"),
	;

	private Integer code;
	private String value;
}
