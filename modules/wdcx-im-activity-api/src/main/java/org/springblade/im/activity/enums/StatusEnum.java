package org.springblade.im.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 状态
 *
 * @author Tyd
 * @date 2021/05/07 17:45
 */
@Getter
@AllArgsConstructor
public enum StatusEnum {

	PENDING(0), SUCCESS(1);

	final int code;
}
