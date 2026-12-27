package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 赠送模型
 *
 * @author lgq
 * @date 2020/3/11 20:01
 */
@Getter
@AllArgsConstructor
public enum LineRechargeGiveModelEnum {

    BL(0, "比例"),
    AB(1, "笔");

    private Integer code;
    private String value;

}
