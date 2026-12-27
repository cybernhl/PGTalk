package org.springblade.im.live.enums;

/**
 * 房间状态
 *
 * @author Tyd
 * @date 2021/01/19 10:21
 */
public enum RoomStatus {
    LIVING(1, "直播中"), REST(0, "休息中");

    private final int status;

    private final String desc;

    public int getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    RoomStatus(int status, String desc) {
        this.status = status;
        this.desc = desc;
    }
}
