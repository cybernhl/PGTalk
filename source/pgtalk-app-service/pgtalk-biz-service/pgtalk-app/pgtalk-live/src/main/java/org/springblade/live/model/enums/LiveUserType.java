package org.springblade.live.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LiveUserType {

	Manage(1),
	Anchor(2),
	;

	private final int userType;

	public static boolean isAnchor(int userType) {
		return Anchor.userType == userType;
	}
}
