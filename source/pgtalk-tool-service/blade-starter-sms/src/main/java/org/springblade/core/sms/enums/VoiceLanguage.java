package org.springblade.core.sms.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.codec.binary.StringUtils;

import java.util.Arrays;

/**
 * 善意语音与系统语言对应关系
 *
 * @author Tyd
 * @date 2021-01-30 19:19
 */
@Getter
@AllArgsConstructor
public enum VoiceLanguage {

    简体("zh-cn","1"),
	繁体("zh-tc","1"),
	英文("en-us","2"),
	日文("zh-jp","4"),
	韩文("zh-ko","9"),
	泰語("zh-th","5"),
	越南语("zh-vn","7");


    private final String lang;

	private final String value;


	public static VoiceLanguage acquireByCode(String code) {
	    return Arrays.stream(values()).filter(v -> StringUtils.equals(code, v.lang)).findFirst()
	            .orElse(繁体);
	}
}
