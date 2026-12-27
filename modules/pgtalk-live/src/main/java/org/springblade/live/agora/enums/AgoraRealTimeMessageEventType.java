package org.springblade.live.agora.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 聲網實時消息
 *
 * @author Tyd
 * @date 2021/03/19 10:27
 */
@Getter
@AllArgsConstructor
public enum AgoraRealTimeMessageEventType {

    CHANNEL_CREATE(101, "创建频道"),
    CHANNEL_DESTROY(102, "销毁频道"),
    BROADCASTER_JOIN_CHANNEL(103, "直播场景下，主播加入频道"),
    BROADCASTER_LEAVE_CHANNEL(104, "直播场景下，主播离开频道"),
    AUDIENCE_JOIN_CHANNEL(105, "直播场景下，观众加入频道"),
    AUDIENCE_LEAVE_CHANNEL(106, "直播场景下，观众离开频道"),
    USER_JOIN_CHANNEL_WITH_COMMUNICATION_MODE(107, "通信场景下，用户加入频道"),
    USER_LEAVE_CHANNEL_WITH_COMMUNICATION_MODE(108, "通信场景下，用户离开频道"),
    CLIENT_ROLE_CHANGE_TO_BROADCASTER(111, "直播场景下，加入频道后，用户将角色切换为主播"),
    CLIENT_ROLE_CHANGE_TO_AUDIENCE(112, "直播场景下，加入频道后，用户将角色切换为观众"),
    ;
    private final Integer type;
    private final String describe;

    private static Map<Integer, AgoraRealTimeMessageEventType> cache = Maps.newHashMap();

    static {
        AgoraRealTimeMessageEventType[] values = AgoraRealTimeMessageEventType.values();
        Arrays.stream(values).forEach(eventType -> {
            cache.put(eventType.getType(), eventType);
        });
    }

    public static AgoraRealTimeMessageEventType getEnumByCode(int code) {
        return cache.get(code);
    }
}
