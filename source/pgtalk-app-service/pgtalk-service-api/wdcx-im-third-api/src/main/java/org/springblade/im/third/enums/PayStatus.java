package org.springblade.im.third.enums;

/**
 * 支付状态
 *
 * @author Tyd
 * @date 2021-02-19 14:15
 */
public enum PayStatus {

	NO_PAY(0), SUCCESS(1), ERROR(2), CANCEL(3);

    final int code;

    PayStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
