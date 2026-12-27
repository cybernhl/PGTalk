package org.springblade.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * PGP購點滿贈活動
 */
@Getter
@AllArgsConstructor
public enum PgpActivity {

	首次購點贈送(0),
	購點贈送(1),
	;
	private int code;
}
