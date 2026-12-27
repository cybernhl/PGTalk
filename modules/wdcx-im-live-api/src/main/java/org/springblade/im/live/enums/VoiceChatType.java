package org.springblade.im.live.enums;

/**
 * 类型
 *
 * @author Tyd
 * @date 2021/03/24 9:35
 */
public enum VoiceChatType {

    TEXT(0, "文字"),
    AUDIO(1, "語音"),
    VIDEO(2, "視訊");

    public final int value;
    public final String name;

    VoiceChatType(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public static VoiceChatType getByCode(int code) {
        for (VoiceChatType value : values()) {
            if (value.value == code) {
                return value;
            }
        }
        return VoiceChatType.TEXT;
    }

    public static void main(String[] args) {
        System.out.println(getByCode(1).name);
    }
}
