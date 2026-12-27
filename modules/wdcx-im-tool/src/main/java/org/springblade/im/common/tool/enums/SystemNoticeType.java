package org.springblade.im.common.tool.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 系統通知類型
 *
 * @author Tyd
 * @date 2022/01/14 17:01
 */
@Getter
@AllArgsConstructor
public enum SystemNoticeType {

	開播通知(0);

	private int type;

	public static SystemNoticeType acquireByCode(int code) {
		return Arrays.stream(values()).filter(v -> Objects.equals(v.type, code)).findFirst()
			.orElse(null);
	}
}
