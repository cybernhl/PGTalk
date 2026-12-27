package org.springblade.im.activity.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RechargeMode {

	ONLINE(0), OFFLINE(1);

	final int code;
}
