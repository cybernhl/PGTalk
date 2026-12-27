package org.springblade.im.finance.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;

/**
 * 资金账户
 *
 * @author Tyd
 * @date 2021/01/16 17:58
 */
@Getter
@AllArgsConstructor
public enum WalletAccountEnum {

    普通账户(0, "普通账户"),
    直播账户(1, "直播账户"),
    商家账户(2, "商家账户"),
    声聊账户(3, "声聊账户"),
    钻石账户(4, "钻石账户"),
	直播钻石账户(5, "直播钻石账户"),
	PT账户(6,"用户PT账户")
    ;

    private Integer code;
    private String value;

	private static Map<Integer, WalletAccountEnum> cache = Maps.newHashMap();

	static {
		WalletAccountEnum[] values = WalletAccountEnum.values();
		Arrays.stream(values).forEach(walletAccount -> {
			cache.put(walletAccount.getCode(), walletAccount);
		});
	}

	public static WalletAccountEnum getEnumByCode(int code) {
		return cache.get(code);
	}
}
