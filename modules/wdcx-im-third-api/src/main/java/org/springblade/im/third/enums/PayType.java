package org.springblade.im.third.enums;

/**
 * 支付状态
 *
 * @author Tyd
 * @date 2021-02-19 14:15
 */
public enum PayType {

	PGP(0), 信用卡(1), 鑽石(2);

    final int code;

    PayType(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
