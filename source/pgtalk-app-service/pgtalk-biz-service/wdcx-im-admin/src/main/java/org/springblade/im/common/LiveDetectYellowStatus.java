package org.springblade.im.common;

public enum LiveDetectYellowStatus {

    待处理(0), 不予处理(1), 禁播(2), 反馈审核结果(3);

    final int code;

    LiveDetectYellowStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
