package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 退款状态
 *
 * @author Tyd
 * @date 2021/03/19 16:25
 */
@Getter
@AllArgsConstructor
public enum RefundStatus {

    PENDING(0), SUCCESS(1);

    final int code;
}
