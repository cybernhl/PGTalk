package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赠送类型
 *
 * @author lgq
 * @date 2020/3/11 20:01
 */
@Getter
@AllArgsConstructor
public enum LineRechargeGiveFlagEnum {

    NO(0, "不赠送"),
    YES(1, "赠送");

    private Integer code;
    private String value;

}
