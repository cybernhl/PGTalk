package org.springblade.im.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 信息类型
 *
 * @author lgq
 * @date 2020/3/11 20:01
 */
@Getter
@AllArgsConstructor
public enum MessageType {

    SMS(0, "短信"),
    VOICE(1, "语音");

    private Integer code;
    private String value;

    public static boolean isVoice(int code){
        return VOICE.code == code;
    }
}
