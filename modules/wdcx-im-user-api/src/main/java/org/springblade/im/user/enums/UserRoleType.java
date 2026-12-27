package org.springblade.im.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户角色类型
 *
 * @author Tyd
 * @date 2021/03/29 17:30
 */
@Getter
@AllArgsConstructor
public enum UserRoleType {

	/**
	 * 商家
	 */
	MERCHANT("merchant", 1),

	/**
	 * 直播代理
	 */
	LIVE_AGENT("live_agent", 2),

	/**
	 * 商家代理商
	 */
	BUSINESS_AGENT("business_agent", 3),

	/**
	 * other
	 */
	OTHER("other", 4),
	;

	final String name;
	final int category;

	/**
	 * 匹配枚举值
	 *
	 * @param name 名称
	 * @return BladeUserEnum
	 */
	public static UserRoleType of(String name) {
		if (name == null) {
			return null;
		}
		UserRoleType[] values = UserRoleType.values();
		for (UserRoleType smsEnum : values) {
			if (smsEnum.name.equals(name)) {
				return smsEnum;
			}
		}
		return null;
	}
}
