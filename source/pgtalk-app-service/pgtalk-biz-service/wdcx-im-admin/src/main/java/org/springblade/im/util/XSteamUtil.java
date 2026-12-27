package org.springblade.im.util;

import com.thoughtworks.xstream.XStream;

/**
 * Xml工具类
 *
 * @author Tyd
 * @date 2019/6/10 14:09
 */
public class XSteamUtil {

    /**
     * 转换不带CDDATA的XML
     *
     * @return
     * @
     */
    private static XStream getXStream() {
        // 实例化XStream基本对象
        XStream xstream = new XStream();
        // 忽视XML与JAVABEAN转换时，XML中的字段在JAVABEAN中不存在的部分
        xstream.ignoreUnknownElements();
        xstream.autodetectAnnotations(true);
        return xstream;
    }

    public static Object toBean(Class<?> clazz, String xml) {
        XStream xstream = getXStream();
        xstream.processAnnotations(clazz);
        Object xmlObject = xstream.fromXML(xml);
        return xmlObject;
    }

	public static String toXml(Object object, Class<?> clazz) {
		XStream xstream = getXStream();
		xstream.processAnnotations(clazz);
		String xmlObject = xstream.toXML(object);
		return xmlObject;
	}
}
