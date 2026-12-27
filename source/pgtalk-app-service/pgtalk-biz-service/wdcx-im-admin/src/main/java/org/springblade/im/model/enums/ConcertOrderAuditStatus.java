package org.springblade.im.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.im.finance.enums.LineRechargeStatus;

/**
 * 演唱會門票審核狀態
 */
@Getter
@AllArgsConstructor
public enum ConcertOrderAuditStatus {

	ING(0, "審核中"),
	SUCCESS(1, "審核成功"),
	FILE(2, "審核失敗");

	private Integer code;
	private String value;

	ConcertOrderAuditStatus(int code, String value) {
		this.code = code;
		this.value = value;
	}

}
