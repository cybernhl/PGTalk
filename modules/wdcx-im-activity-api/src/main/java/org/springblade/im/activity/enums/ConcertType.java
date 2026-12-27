package org.springblade.im.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 演唱會類型
 *
 * @author Tyd
 * @date 2022/03/22 10:20
 */
@Getter
@AllArgsConstructor
public enum ConcertType {

	校園演唱會(0),
	大型演唱會(1),
	;

	private int code;
}
