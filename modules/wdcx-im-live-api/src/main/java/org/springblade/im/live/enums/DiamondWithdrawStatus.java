package org.springblade.im.live.enums;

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
public enum DiamondWithdrawStatus {

    未结算(0, "未结算"),
    已结算(1, "已结算"),
    ;

    private Integer code;
    private String value;

}
