package org.springblade.third.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 回调状态
 */
@Getter
@AllArgsConstructor
public enum CallbackStatus {

	CALLBACK_WAIT(0), CALLBACK_SUCCESS(1), CALLBACK_ERROR(2);

	private Integer code;
}
