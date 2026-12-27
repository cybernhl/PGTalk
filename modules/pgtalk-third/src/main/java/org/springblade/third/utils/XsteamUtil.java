package org.springblade.third.utils;


import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.core.ClassLoaderReference;

/**
 * Xml工具类
 *
 * @author Tyd
 * @date 2019/6/10 14:09
 */
public class XsteamUtil {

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
        xstream.allowTypesByWildcard(new String[] {
                "com.yx.base.service.currency.**"
        });

        return xstream;
    }

    public static Object toBean(Class<?> clazz, String xml) {
        XStream xstream = getXStream();
        xstream.processAnnotations(clazz);
        xstream.setClassLoader(new ClassLoaderReference(XStream.class.getClassLoader()).getReference());
        Object xmlObject = xstream.fromXML(xml);
        return xmlObject;
    }
}
