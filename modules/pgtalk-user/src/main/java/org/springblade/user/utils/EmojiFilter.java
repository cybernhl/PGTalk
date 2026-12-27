
package org.springblade.user.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Title: EmojiFilter.java
 * @Package com.yx.base.util
 * @Description: 过滤微信昵称的表情
 * @author LN
 * @date 2018年12月6日
 * @version V1.0
 */
public class EmojiFilter {

	public static String filterEmoji(String source) {
        if (source == null){
            return source;
        }
        Pattern emoji = Pattern.compile("[\ud83c\udc00-\ud83c\udfff]|[\ud83d\udc00-\ud83d\udfff]|[\u2600-\u27ff]",
                Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE);
        Matcher emojiMatcher = emoji.matcher(source);
        if (emojiMatcher.find()) {
            source = emojiMatcher.replaceAll("*");
            return source;
        }
        return source;
    }

	/***
	 *
	 * @Title: isSpecialChar
	 * @Description: 检测是否含有特殊字符
	 * @param @param str
	 * @param @return    参数
	 * @return boolean    返回类型
	 * @throws
	 */
	 public static boolean isSpecialChar(String str) {
	    String regEx = "[ _`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]|\n|\r|\t";
	    Pattern p = Pattern.compile(regEx);
	    Matcher m = p.matcher(str);
	    return m.find();
	 }
}
