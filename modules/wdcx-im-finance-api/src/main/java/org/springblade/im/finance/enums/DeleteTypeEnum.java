package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 第三方类型
 *
 * @author Tyd
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum DeleteTypeEnum {

    NO(0, "未刪除"),
    YES(1, "刪除");

    private Integer code;
    private String value;

}
