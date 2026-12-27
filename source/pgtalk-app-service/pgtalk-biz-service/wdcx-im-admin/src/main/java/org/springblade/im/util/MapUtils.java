package org.springblade.im.util;

import org.apache.commons.lang3.ArrayUtils;
import org.springblade.core.tool.utils.StringUtil;

import java.beans.PropertyDescriptor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/06/23 14:16
 */
public class MapUtils {

	public static Map<String, String> convertObjectToMap(Object obj, Class clazz) throws Exception {
		Map<String, String> dstMap = new HashMap<>();
		Field[] fields1 = obj.getClass().getDeclaredFields();
		Field[] fields2 = obj.getClass().getSuperclass().getDeclaredFields();
		Field[] fields = ArrayUtils.addAll(fields1, fields2);
		for (Field field : fields) {
			if ("serialVersionUID".equals(field.getName())) {
				continue;
			}
			String dstName = camelToUnderline(field.getName());
			PropertyDescriptor pd = new PropertyDescriptor(field.getName(), clazz);
			Method method = pd.getReadMethod();
			Object dstObject = method.invoke(obj);
			dstMap.put(dstName, StringUtil.isEmpty(dstObject) ? "" : dstObject.toString());
		}
		return dstMap;
	}

	private static final char UNDERLINE = '_';

	private static String camelToUnderline(String param) {

		if (StringUtil.isEmpty(param)) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		int len = param.length();
		for (int i = 0; i < len; i++) {
			char c = param.charAt(i);
			if (Character.isUpperCase(c)) {
				sb.append(UNDERLINE);
				sb.append(Character.toLowerCase(c));
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}
}
