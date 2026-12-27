package org.springblade.live.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 直播內容排序
 *
 * @author Tyd
 * @date 2022/03/07 17:05
 */
@Getter
@AllArgsConstructor
public enum LiveContentSorting {

	Customize(0),
	Diamond(1),
	Achievement(2),
	;

	final int code;

	public static LiveContentSorting acquireByCode(int code) {
	    return Arrays.stream(values()).filter(v -> Objects.equals(v.code, code)).findFirst()
	            .orElse(null);
	}
}
