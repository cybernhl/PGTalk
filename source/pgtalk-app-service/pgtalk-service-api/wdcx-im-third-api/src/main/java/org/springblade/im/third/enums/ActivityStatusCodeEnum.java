package org.springblade.im.third.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.api.IResultCode;

/**
 * 第三方验签
 *
 * @author Tyd
 * @date 2020-08-21 15:01
 */
@Getter
@AllArgsConstructor
public enum ActivityStatusCodeEnum implements IResultCode {

    USER_NOT_EXIST(1100, "用戶不存在"),
    RED_PACKAGE_ERROR(1101, "紅包處理失敗"),
    MONEY_ERROR(1102, "支付金額錯誤"),
    INSUFFICIENT_BALANCE_ERROR(1103, "PGP點數不足"),
    GET_USER_INFO_ERROR(1104, "獲取用戶信息失敗"),
    AUTH_EXPIRED(1105, "授權過期,請重新登錄"),
    PRIZE_ERROR(1106, "獎品錯誤"),
    ;


    private int code;

    private String message;

}
