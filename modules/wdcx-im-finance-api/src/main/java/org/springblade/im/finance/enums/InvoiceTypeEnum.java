package org.springblade.im.finance.enums;

import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.Map;

/**
 *
 *電子發票狀態枚舉
 * @author LGQ
 * @date 2020/3/12 11:21
 */
@Getter
public enum InvoiceTypeEnum {

	NO("0", "無需生成"),
	SUSS("1", "成功"),
	FILE("2", "失敗"),
	VOID("3", "已作廢"),
	VOID_FILE("4", "作廢失敗"),
	;

    private String code;
    private String value;

	InvoiceTypeEnum(String code, String value) {
		this.code = code;
		this.value = value;
	}

	static final Map<String, InvoiceTypeEnum> cached = Maps.newLinkedHashMap();

	static {
		for (InvoiceTypeEnum code : InvoiceTypeEnum.values()) {
			cached.put(code.code, code);
		}
	}

	public static final InvoiceTypeEnum getEnum(String code) {
		return cached.get(code);
	}
}
