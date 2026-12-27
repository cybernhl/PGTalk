package org.springblade.im.connnection.mq.consumer;


import org.springblade.im.common.tool.consant.DeviceType;

/**
 * 设备类型
 *
 * @author azx
 * @date 2020/12/09 15:35
 */
public interface DeviceTypeDeclare {

    /**
     * 设备类型
     *
     * @return 设备类型： 移动端/web端
     */
    DeviceType getDeviceType();
}
