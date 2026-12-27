package org.springblade.im.live.enums;

/**
 * @author Tyd
 * @date 2021/03/24 9:43
 */
public enum  VoiceOrderStatus {

    INIT(0, "初始状态"),
    DOING(1, "通话中"),
    END(2, "结束状态");

    public final int value;
    public final String name;

    VoiceOrderStatus(int value, String name) {
        this.value = value;
        this.name = name;
    }
}
