package org.springblade.im.push.service;

import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息同步
 *
 * @author azx
 * @date 2020/12/08 16:14
 */
@Component
public class SyncChatHandlerManager {

    @Autowired
    private UserRedisMap userRedisMap;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private MsgManager msgManager;

    /**
     * 同步消息到其他设备
     *
     * @param data 消息
     */
    public void doSendOtherDeviceMsg(ImMessage data) {
        long fromId = data.getFromId();
        int device = data.getDevType();
        DeviceType deviceType = getDeviceType(device);

        if (deviceType == DeviceType.MOBILE) {
            String webServerName = userRedisMap.getUserIp(fromId, DeviceType.WEB);
            if (StringUtils.isNotBlank(webServerName)) {
                // 发送一条消息给自己的Web端
                producerManger.sendForwardMsgToWeb(fromId, data, webServerName);
            }
        }
        if (deviceType == DeviceType.WEB) {
            String mobileServerName = userRedisMap.getUserIp(fromId, DeviceType.MOBILE);
            if (StringUtils.isNotBlank(mobileServerName)) {
                // 发送一条消息给自己的移动端
                producerManger.sendForwardMsgToClient(fromId, data, mobileServerName);
            } else { // app 不在线，web在线
                String sessionObj = data.getDestId() + "-" + data.getFromType();
                msgManager.incrSyncCount(fromId, sessionObj);

                if (MessageUtils.saveCountMessageType(data.getMessageType())) {
                    String sessionDialog = RedisConstant.getSessionsMsgKey(data.getFromId(), sessionObj);
                    msgManager.updateNewMsg(sessionDialog, JSONObject.toJSONString(data));
                }

            }
        }
    }

    public DeviceType getDeviceType(int device) {
        if (device == IMConstants.DEV_ANDROID || device == IMConstants.DEV_IOS) {
            return DeviceType.MOBILE;
        } else if (device == IMConstants.DEV_WEB) {
            return DeviceType.WEB;
        }
        return null;
    }
}
