package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 充值来源
 *
 * @author Tyd
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum FormTypeEnum {

    HT(1, "后台充值");

    private Integer code;
    private String value;

}
