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
public enum LiveWithdrawStatus {

    待审核(0, "待审核"),
    成功(1, "成功"),
    失败(2, "失败"),
    ;

    private Integer code;
    private String value;

}
