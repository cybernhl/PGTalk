package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 提现状态
 *
 * @author Tyd
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum WithdrawStatus {

    待审核(0, "待审核"),
    结算中(1, "结算中"),
    已完成(2, "已完成"),
    已取消(-1, "已取消"),
    ;

    private Integer code;
    private String value;

}
