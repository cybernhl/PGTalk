package org.springblade.im.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.utils.Func;

import java.util.Arrays;

/**
 * 提现状态
 *
 * @author Tyd
 * @date 2020-07-16 15:03
 */
@Getter
@AllArgsConstructor
public enum AgentLiveWithdrawStatusEnum {

	待审核(0, "待審核"),
	出款中(1, "出款中"),
	已完成(2, "已完成"),
	不通過(3, "不通過"),
	;

	private Integer code;
	private String value;

	public static AgentLiveWithdrawStatusEnum acquireByCode(int code) {
	    return Arrays.stream(values()).filter(v -> Func.equals(v.code, code)).findFirst()
	            .orElse(null);
	}
}
