package org.springblade.third.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.utils.Func;

import java.util.Arrays;

/**
 * app类型
 *
 * @author Tyd
 * @date 2021/06/09 18:14
 */
@Getter
@AllArgsConstructor
public enum AppType {

	APP("APP"), WEB("WEB"), QRCODE("QRCODE"), MICROPAY("MICROPAY");

	String value;

	public static AppType acquireByCode(String code) {
	    return Arrays.stream(values()).filter(v -> Func.equals(v.value, code)).findFirst()
	            .orElse(null);
	}
}
