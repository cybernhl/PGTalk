package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 收入支出
 *
 * @author Tyd
 * @date 2020/07/29 10:48
 */
@Getter
@AllArgsConstructor
public enum IncomeAndExpenses {

	收入(1, "收入"),
	支出(-1, "支出");

	private Integer code;
	private String value;


}
