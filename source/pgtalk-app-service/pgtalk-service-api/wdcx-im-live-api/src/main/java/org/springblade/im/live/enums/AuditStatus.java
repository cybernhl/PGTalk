package org.springblade.im.live.enums;

public enum AuditStatus {

    NO_SUBMIT(-1), AUDITING(0), SUCCESS(1), ERROR(2);

    final int code;

    AuditStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
