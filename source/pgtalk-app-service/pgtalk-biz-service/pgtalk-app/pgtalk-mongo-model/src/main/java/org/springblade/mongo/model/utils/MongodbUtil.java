package org.springblade.mongo.model.utils;

import org.apache.commons.lang3.StringUtils;

/**
 * 工具類
 *
 * @author Tyd
 * @date 2021/11/22 16:27
 */
public class MongodbUtil {

	/**
	 * 特殊符號轉義
	 * @param keyword
	 * @return
	 */
	public static String escapeExprSpecialWord(String keyword) {
		if (StringUtils.isNotBlank(keyword)) {
			String[] fbsArr = { "\\", "$", "(", ")", "*", "+", ".", "[", "]", "?", "^", "{", "}", "|" };
			for (String key : fbsArr) {
				if (keyword.contains(key)) {
					keyword = keyword.replace(key, "\\" + key);
				}
			}
		}
		return keyword;
	}
}
