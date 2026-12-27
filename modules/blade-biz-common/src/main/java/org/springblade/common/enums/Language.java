package org.springblade.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;

/**
 * 语言
 *
 * @author Tyd
 * @date 2021-01-30 19:19
 */
@Getter
@AllArgsConstructor
public enum Language {

    简体("zh-cn", "zh_CN"), 繁体("zh-tc", "zh_TW"), 英文("en-us", "en_US"), 日文("zh-jp", "en_JP"), 韩文("zh-ko", "en_KO"), 泰語("zh-th", "en_TH"), 越南语("zh-vn", "en_VN");


    private final String lang;

	private final String value;

	public static Language acquireByCode(String code) {
	    return Arrays.stream(values()).filter(v -> StringUtils.equals(code, v.lang)).findFirst()
	            .orElse(繁体);
	}
}
