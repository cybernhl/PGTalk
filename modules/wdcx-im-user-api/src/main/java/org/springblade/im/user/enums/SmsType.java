package org.springblade.im.user.enums;


import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.Map;

@Getter
public enum SmsType {

    注册(0, "注册"),
    登录(1, "登录"),
    找回密码(2, "修改登录密码"),
    暂没使用(3, "暂没使用"),
    更换手机号(4, "更换手机号"),
    实名认证(5, "实名认证"),
    支付密码(6, "支付密码"),
    购买靓号订单( 7,"购买靓号订单"),
    充值( 8,"充值"),
	演唱會( 9,"演唱會"),
    ;


    int code;
    String value;

    SmsType(Integer code, String value) {
        this.code = code;
        this.value = value;
    }


    public static boolean isRegister(int code) {
        return 注册.code == code || 更换手机号.code == code;
    }



    static Map<Integer, SmsType> cached = Maps.newLinkedHashMap();

    static {
        for (SmsType code : SmsType.values()) {
            cached.put(Integer.valueOf(code.code), code);
        }
    }

    public static SmsType getEnum(int code) {
        return cached.get(code);
    }


}
