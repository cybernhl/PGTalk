package org.springblade.im.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.utils.Func;

import java.util.Arrays;

/**
 * 结账类型
 *
 * @author Tyd
 * @date 2021/06/25 15:45
 */
@Getter
@AllArgsConstructor
public enum AgentWithdrawCheckoutPeriod {

	每周(1, "每周"),
	半月(2, "半月"),
	每月(3, "每月"),
	;

	private Integer code;
	private String value;

	public static AgentWithdrawCheckoutPeriod acquireByCode(int code) {
		return Arrays.stream(values()).filter(v -> Func.equals(v.code, code)).findFirst()
			.orElse(null);
	}
}
