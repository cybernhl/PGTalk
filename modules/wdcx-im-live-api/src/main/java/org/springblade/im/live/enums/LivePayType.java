package org.springblade.im.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 直播结账类型
 *
 * @author Tyd
 * @date 2021/01/20 9:47
 */
@Getter
@AllArgsConstructor
public enum LivePayType {

    转到PGP(0), 转到银行卡(1);

    final private int code;

}
