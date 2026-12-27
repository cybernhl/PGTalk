package org.springblade.im.activity.enums;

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
public enum PopularizeSettlementStatus {

    待审核(0, "待审核"),
    结算中(1, "结算中"),
	已结算(2, "已结算"),
	审核失败(3, "审核失败"),
    ;

    private Integer code;
    private String value;

}
