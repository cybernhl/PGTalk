package org.springblade.im.live.enums;

/**
 * 主播状态
 *
 * @author Tyd
 * @date 2021/01/19 10:14
 */
public enum UserStatus {

    NORMAL(1, "正常"), DISABLED(0, "禁播");

    private final int status;

    private final String desc;

    public int getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    UserStatus(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }
}
