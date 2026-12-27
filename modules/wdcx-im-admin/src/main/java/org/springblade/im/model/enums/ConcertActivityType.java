package org.springblade.im.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 演唱類型
 */
@Getter
@AllArgsConstructor
public enum ConcertActivityType {
	校園演唱會(0,"校園演唱會"),
	大型演唱會(1,"大型演唱會");

	private Integer code;
	private String value;

	ConcertActivityType(int code, String value) {
		this.code = code;
		this.value = value;
	}
}
