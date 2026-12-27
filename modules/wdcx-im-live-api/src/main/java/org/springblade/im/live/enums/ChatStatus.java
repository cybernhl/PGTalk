package org.springblade.im.live.enums;

/**
 * 声聊主播状态
 *
 * @author azx
 * @date 2021/03/19 10:40
 */
public enum ChatStatus {

    OFFLINE(0, "离线"),
    ONLINE(1, "在线"),
    BUSY(2, "忙碌");

    public final int value;
    public final String name;

    ChatStatus(int value, String name) {
        this.value = value;
        this.name = name;
    }

}
