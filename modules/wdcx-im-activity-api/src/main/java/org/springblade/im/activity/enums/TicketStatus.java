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
public enum TicketStatus {

	UNUSED(0), USED(1), EXPIRED(2);

	final int code;
}
