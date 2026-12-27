package org.springblade.im.finance.enums;

import com.google.common.collect.Maps;

import java.util.Arrays;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/03/25 19:43
 */
public enum  WithdrawType {


    LIVE(0,"直播"), VOICE(1,"声聊"),  BUSINESS(2,"商家");

    public final int value;
    public final String name;

    WithdrawType(int value, String name) {
        this.value = value;
        this.name = name;
    }

    private static Map<Integer, WithdrawType> cache = Maps.newHashMap();

    static {
        WithdrawType[] values = WithdrawType.values();
        Arrays.stream(values).forEach(withdrawType -> {
            cache.put(withdrawType.value, withdrawType);
        });
    }

    public static WithdrawType getEnumByCode(int code) {
        return cache.get(code);
    }
}
