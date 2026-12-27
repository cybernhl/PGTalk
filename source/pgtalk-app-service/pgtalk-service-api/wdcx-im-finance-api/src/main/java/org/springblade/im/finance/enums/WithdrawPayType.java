package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 提现支付方式
 *
 * @author Tyd
 * @date 2021/03/22 20:06
 */
@Getter
@AllArgsConstructor
public enum WithdrawPayType {

    转到银行卡(0), 金砖(1), 富比世(2), 转到PGP(3)
    ;

    final private int code;
}
