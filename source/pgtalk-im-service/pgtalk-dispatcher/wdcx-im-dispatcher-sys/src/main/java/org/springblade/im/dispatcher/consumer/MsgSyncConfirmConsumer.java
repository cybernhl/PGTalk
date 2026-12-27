package org.springblade.im.dispatcher.consumer;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.common.mq.constant.MqConstant;
import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.push.producer.ProducerManger;
import org.springblade.im.push.service.SyncChatHandlerManager;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 设备消息同步确认消费者
 *
 * @author azx
 * @date 2020/12/08 17:36
 */
@Component
@Slf4j
@RabbitListener(queues = MqConstant.QUEUE_SYNC_MSG_CONFIRM_FROM_CLIENT)
public class MsgSyncConfirmConsumer extends AbstractSyncConsumer<ImMessage> {

    @Autowired
    private UserRedisMap userRedisMap;

    @Autowired
    private SyncChatHandlerManager syncChatHandlerManager;

    @Autowired
    private ProducerManger producerManger;

    @Override
    public boolean execute(ImMessage msg) throws Exception {
        log.info("收到同步消息：{}", JSONObject.toJSONString(msg));
        long fromId = msg.getFromId();
        int device = msg.getDevType();
        DeviceType deviceType = syncChatHandlerManager.getDeviceType(device);
        if (deviceType == DeviceType.MOBILE) {
            String webServerName = userRedisMap.getUserIp(fromId, DeviceType.WEB);
            if (StringUtils.isNotBlank(webServerName)) {
                producerManger.sendMsgSyncNotifyWeb(msg, webServerName);
            }
        } else if (deviceType == DeviceType.WEB) {
            String mobileServerName = userRedisMap.getUserIp(fromId, DeviceType.MOBILE);
            if (StringUtils.isNotBlank(mobileServerName)) {
                producerManger.sendMsgSyncNotifyMobile(msg, mobileServerName);
            }
        }
        return true;
    }

    @Override
    protected ImMessage getMessage(byte[] data) throws Exception {
        return SerializingUtil.deserialize(data,ImMessage.class);
    }

    @Override
    public String getConsumerType() {
        return "设备消息同步确认消费者";
    }
}
