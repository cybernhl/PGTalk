package org.springblade.im.connnection.mq.consumer.sync;

import com.alibaba.fastjson.JSONObject;
import com.corundumstudio.socketio.AckCallback;
import com.corundumstudio.socketio.SocketIOClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.consumer.AbstractSyncConsumer;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.connnection.conf.GlobalData;
import org.springblade.im.connnection.conf.ImSocketConfig;
import org.springblade.im.connnection.mq.consumer.DeviceTypeDeclare;
import org.springblade.im.connnection.service.chat.ClientMapService;
import org.springblade.im.connnection.util.EncryptUtil;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.mq.utils.SerializingUtil;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 消息同步
 *
 * @author azx
 * @date 2020/12/09 16:11
 */
@Slf4j
public abstract class AbstractMsgSyncNotifyConsumer extends AbstractSyncConsumer<ImMessage> implements DeviceTypeDeclare {

    @Autowired
    private ClientMapService clientMapService;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private ImSocketConfig socketConfig;

    @Override
    public boolean execute(ImMessage data) {
        try {
            log.info("发送同步消息给{}，消息：{}",getDeviceType(), JSONObject.toJSONString(data));
            long userId = data.getFromId();
            SocketIOClient client = clientMapService.getClient(userId, getDeviceType());
            if (client != null) {
                try {
                    sendMsg(client, data);
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            } else {
                log.error("连接不存在：{},设备{}", userId, getDeviceType().getDesc());
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return true;
    }

    @Override
    protected ImMessage getMessage(byte[] data) throws Exception {
        return SerializingUtil.deserialize(data,ImMessage.class);
    }

    @Override
    public String getConsumerType() {
        return "设备同步确认通知消费者";
    }

    private void sendMsg(SocketIOClient client, ImMessage msg) {
        log.info("同步消息给客户端,msg: {}", JSONObject.toJSONString(msg));
        client.sendEvent(IMConstants.IM_EVENT_CHAT, new AckCallback<String>(String.class, GlobalData.DEFAULT_ACK_TIME_OUT) {
            @Override
            public void onSuccess(String result) {
                log.info("{}同步消息成功接收,msg: {}",getDeviceType().getDesc(), JSONObject.toJSONString(msg));
            }
            @Override
            public void onTimeout() {
                log.error("{}同步消息消息推送超时：msg: {}",getDeviceType().getDesc(),JSONObject.toJSONString(msg));
            }
        }, encryptUtil.encrypt(JSONObject.toJSONString(msg), socketConfig.getChatSecretKey()));
    }
}
