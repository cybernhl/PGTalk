package org.springblade.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 是否启用
 *
 * @author Tyd
 * @date 2020/3/11 20:01
 */
@Getter
@AllArgsConstructor
public enum IsEnable{

    notEnabled(0, "不启用"),
    enabled(1, "启用");

    private Integer code;
    private String value;

    public static boolean isEnable(int code){
        return enabled.code == code;
    }
}
