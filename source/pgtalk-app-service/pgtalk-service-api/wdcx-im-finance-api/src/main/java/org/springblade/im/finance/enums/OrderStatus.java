package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态
 *
 * @author Tyd
 * @date 2021/03/19 16:25
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {

    Normal(0), Refund(1);

    final int code;
}
