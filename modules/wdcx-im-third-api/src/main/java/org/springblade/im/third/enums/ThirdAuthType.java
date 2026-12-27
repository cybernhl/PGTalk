package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 第三方授权
 *
 * @author Tyd
 * @date 2021/03/04 15:25
 */
@Getter
@AllArgsConstructor
public enum ThirdAuthType {

    jz("金砖"),fbs("富比世"),dw("多多钱包"),cq("CQ理发")
    ;

    private String value;
}
