package org.springblade.im.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 直播货币类型
 *
 * @author Tyd
 * @date 2021/06/22 18:01
 */
@Getter
@AllArgsConstructor
public enum LiveCurrencyType {

	PGP(0), 钻石(1);

	private int code;
}
