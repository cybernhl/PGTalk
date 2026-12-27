package org.springblade.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 是否
 *
 * @author Tyd
 * @date 2020-07-16 15:03
 */
@Getter
@AllArgsConstructor
public enum YesNoEnum {

	否(0, "否"),
	是(1, "是")
	;

	private Integer code;
	private String value;

	public static YesNoEnum acquireByCode(int code) {
	    return Arrays.stream(values()).filter(v -> Objects.equals(v.code, code)).findFirst()
	            .orElse(null);
	}
}
