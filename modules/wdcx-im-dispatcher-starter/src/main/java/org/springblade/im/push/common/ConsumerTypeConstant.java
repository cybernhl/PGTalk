package org.springblade.im.push.common;

import org.springblade.im.common.tool.consant.IMConstants;

/**
 * @author Tyd
 * @date 2021/06/07 10:19
 */
public enum ConsumerTypeConstant {

    P2P(IMConstants.MSG_FROM_P2P, "个人"),
    GROUP(IMConstants.MSG_FROM_GROUP, "群组"),
    SYSTEM_NOTICE(IMConstants.MSG_FROM_SYS, "系统消息"),
    VOICE_CHAT(IMConstants.MSG_FROM_VOICE, "声聊"),
    LIVE(IMConstants.MSG_FROM_LIVE, "直播");

    private final int value;

    private final String name;

    ConsumerTypeConstant(int value, String name) {
        this.value = value;
        this.name = name;
    }

    public int getValue() {
        return value;
    }

    public String getName() {
        return name;
    }
}
