package org.springblade.im.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 虚拟账号类型
 *
 * @author Tyd
 * @date 2020/3/12 11:21
 */
@Getter
@AllArgsConstructor
public enum BankAccountType {

    KJ("kj", "凱基"),
    YX("yx", "陽信"),
    TX("tx", "台新"),
    ZX("zx", "中信"),
    ZXBC("zxbc", "中信超商"),
    ;

    private String code;
    private String value;

	public static BankAccountType acquireByCode(String code) {
	    return Arrays.stream(values()).filter(v -> v.code.equals(code)).findFirst()
	            .orElse(null);
	}

}
