package org.springblade.im.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型
 *
 * @author Tyd
 * @date 2021/06/22 16:35
 */
@Getter
@AllArgsConstructor
public enum UserType {

	Anchor(0), Agent(2);

	private Integer code;


}
