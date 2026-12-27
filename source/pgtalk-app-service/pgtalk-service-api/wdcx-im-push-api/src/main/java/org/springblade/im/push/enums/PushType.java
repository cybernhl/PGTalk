package org.springblade.im.push.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 推送类型
 *
 * @author Tyd
 * @date 2021/03/17 19:17
 */
@Getter
@AllArgsConstructor
public enum PushType {

    极光(0),
    谷歌(1),
    AIRSHIP(2),
    阿里云(3),
    PUSH_SERVER(4),
    ;

    private Integer code;

    private static Map<Integer, PushType> cache = Maps.newHashMap();

    static {
        PushType[] values = PushType.values();
        Arrays.stream(values).forEach(pushType -> {
            cache.put(pushType.getCode(), pushType);
        });
    }

    public static PushType getEnumByCode(int code) {
        return cache.get(code);
    }

}
