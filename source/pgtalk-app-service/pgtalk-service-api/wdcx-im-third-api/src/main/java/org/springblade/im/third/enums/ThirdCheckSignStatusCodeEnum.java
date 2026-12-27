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
public enum ThirdCheckSignStatusCodeEnum implements IResultCode {

    SIGN_ERROR(1000, "驗簽失敗"),
    PARAM_ERROR(1001, "參數錯誤"),
    AUTH_ERROR(1002, "授權不匹配"),
    SIGN_FAIL_ERROR(1003, "簽名已失效"),
    SIGN_EXPIRED_ERROR(1004, "簽名已過期"),
    TIMESTAMP_ERROR(1005, "鑒權時間戳確實或異常"),
    AUTH_USER_NOT_EXIST(1006, "授權用戶不存在"),
    AUTH_EXPIRED(1007, "授權過期,請重新授權"),
    TOKEN_ERROR(1008, "憑證校驗不通過"),
    IP_CHECK_ERROR(1009, "非法IP訪問"),
    DOMAIN_CHECK_ERROR(1010, "非法域名訪問"),
    ;


    private int code;

    private String message;

}
