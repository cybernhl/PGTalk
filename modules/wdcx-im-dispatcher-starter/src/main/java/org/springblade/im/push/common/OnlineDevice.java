package org.springblade.im.push.common;


import org.springblade.im.common.tool.consant.DeviceType;

import java.util.Map;

/**
 * 在线设备
 *
 * @author Tyd
 * @date 2020/12/17 17:11
 */
public enum OnlineDevice {
    /**
     * 移动端在线
     */
    MOBILE,
    /**
     * WEB端在线
     */
    WEB,
    /**
     * 两端同时在线
     */
    ALL,
    /**
     * 没有设备在线
     */
    NONE;

    public static OnlineDevice of(Map<DeviceType,String> deviceMap) {
        if (deviceMap.isEmpty()) {
            return OnlineDevice.NONE;
        } else if (deviceMap.containsKey(DeviceType.MOBILE) && deviceMap.containsKey(DeviceType.WEB)) {
            return OnlineDevice.ALL;
        } else if(deviceMap.containsKey(DeviceType.MOBILE)) {
            return OnlineDevice.MOBILE;
        } else {
            return OnlineDevice.WEB;
        }
    }
}
