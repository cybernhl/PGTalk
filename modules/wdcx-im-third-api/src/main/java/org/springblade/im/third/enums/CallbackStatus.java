package org.springblade.im.third.enums;

/**
 * 回调状态
 *
 * @author Tyd
 * @date 2021-02-19 14:15
 */
public enum CallbackStatus {

	PENDING(0), SUCCESS(1), ERROR(2);

    final int code;

    CallbackStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
