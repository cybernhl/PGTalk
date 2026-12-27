package org.springblade.im.user.enums;


import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public enum SmsSendState {

    成功(0, "短信發送成功"),
    失败(1, "短信發送失敗"),
    超次(2, "發送短信次數已達上限"),
    滑块验证失败(3, "滑塊驗證失敗"),
    该号码已被注册(4, "該號碼已被註冊"),
    手機格式不正確(5, "手機格式不正確"),
    校验滑块(6, "校验滑块"),
    ;


    int code;
    String value;

}
