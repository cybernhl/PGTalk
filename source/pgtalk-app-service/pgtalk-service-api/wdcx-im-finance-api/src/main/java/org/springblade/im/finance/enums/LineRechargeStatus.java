package org.springblade.im.finance.enums;

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

/**
 * 線下支付狀態
 *
 * @author lgq
 * @date 2020/3/11 20:01
 */
@Getter
@AllArgsConstructor
public enum LineRechargeStatus {

    ING(0, "審核中"),
    SUCCESS(1, "充值成功"),
    FILE(2, "充值失敗"),
    CANCEL(3, "匯款取消");

    private Integer code;
    private String value;

	LineRechargeStatus(int code, String value) {
		this.code = code;
		this.value = value;
	}

	static final Map<Integer, LineRechargeStatus> cached = Maps.newLinkedHashMap();

	static {
		for (LineRechargeStatus code : LineRechargeStatus.values()) {
			cached.put(code.code, code);
		}
	}

	public static final LineRechargeStatus getEnum(Integer code) {
		return cached.get(code);
	}
}
