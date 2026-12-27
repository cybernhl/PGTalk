package org.springblade.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * PGP購點滿贈活動贈送方式
 */
@Getter
@AllArgsConstructor
public enum PgpGiftWay {
	單次(0),
	纍計(1),
	;
	private int code;
}
