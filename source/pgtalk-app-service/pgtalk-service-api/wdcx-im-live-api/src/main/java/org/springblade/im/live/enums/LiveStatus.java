package org.springblade.im.live.enums;

/**
 * 直播状态
 *
 * @author Tyd
 * @date 2021/01/19 10:14
 */
public enum LiveStatus {

    FINISHED(0, "已结束"),
    LIVING(1, "正在直播");

    private final int status;

    private final String desc;

    public int getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    LiveStatus(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }
}
