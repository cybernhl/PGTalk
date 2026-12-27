package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 第三方类型
 *
 * @author Tyd
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum ThirdType {

    JZ("jz", "金砖"),
    FBS("fbs", "富比世"),
    HK("hk", "汇款"),
    ZS("zs", "赠送");

    public final String code;
    public final String value;

    public static boolean isVenus(String code) {
        return JZ.code.equalsIgnoreCase(code);
    }
}
