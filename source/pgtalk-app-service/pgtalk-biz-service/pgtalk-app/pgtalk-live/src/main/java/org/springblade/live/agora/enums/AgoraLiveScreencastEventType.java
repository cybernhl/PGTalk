package org.springblade.live.agora.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 聲網投屏
 *
 * @author Tyd
 * @date 2021/03/19 10:27
 */
@Getter
@AllArgsConstructor
public enum AgoraLiveScreencastEventType {

	PLAYER_CREATED(1, "云端播放器创建成功"),
	PLAYER_DESTROYED(3, "云端播放器销毁成功"),
	PLAYER_STATUS_CHANGED(4, "云端播放器运行状态改变"),
    ;
    private final Integer type;
    private final String describe;

    private static Map<Integer, AgoraLiveScreencastEventType> cache = Maps.newHashMap();

    static {
        AgoraLiveScreencastEventType[] values = AgoraLiveScreencastEventType.values();
        Arrays.stream(values).forEach(eventType -> {
            cache.put(eventType.getType(), eventType);
        });
    }

    public static AgoraLiveScreencastEventType getEnumByCode(int code) {
        return cache.get(code);
    }
}
