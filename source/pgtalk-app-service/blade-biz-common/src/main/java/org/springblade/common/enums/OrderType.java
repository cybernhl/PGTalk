package org.springblade.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 支付状态
 *
 * @author Tyd
 * @date 2021-02-19 14:15
 */
@Getter
@AllArgsConstructor
public enum OrderType {

	QRCode(0, "掃碼支付"),
	Taxi(1, "台灣大車隊"),
	BuyPGP(2, "PG點數"),
	Diamond(3, "直播鑽石"),
	Delivery(4, "外送服務"),
	DeliveryTips(5, "外送服務小費"),
	Movie(6, "PGTV收看費用"),
	Blessing(7, "祈福點燈"),
	PgPay(8, "PG支付"),
	Concert(9, "演唱會"),

	Bind(10, "綁定信用卡")
	;

    final int code;
	final String value;

	public static OrderType acquireByCode(int code) {
	    return Arrays.stream(values()).filter(v -> Objects.equals(v.code, code)).findFirst()
	            .orElse(null);
	}
}
