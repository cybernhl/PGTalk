package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账号类型
 *
 * @author Tyd
 * @date 2021/01/19 10:14
 */
@Getter
@AllArgsConstructor
public enum AccountType {

    实体账号(0),
    虚拟账号(1),
    移动支付(2),
	;

    private final int type;

}
