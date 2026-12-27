package org.springblade.im.dispatcher.consumer;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.user.UserDoNotDisturbManager;
import org.springblade.common.cache.voicechat.VoiceChatCacheManger;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.dispatcher.service.VoiceChatService;
import org.springblade.im.push.common.BaseForwardMsgConsumer;
import org.springblade.im.push.common.ConsumerTypeConstant;
import org.springblade.im.push.common.OnlineDevice;
import org.springblade.im.push.producer.ProducerManger;
import org.springblade.im.push.service.CallHandlerManger;
import org.springblade.im.push.service.UserCacheManger;
import org.springblade.im.push.service.UserIsTurnOnDoNotDisturbService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * @author Tyd
 */
@Slf4j
@RabbitListener(queues = RabbitConstant.QUEUE_MSG_FROM_VOICE_CHAT)
@Component
public class VoiceMessageConsumer extends BaseForwardMsgConsumer {

    @Autowired
    private CallHandlerManger callHandlerManger;
    @Autowired
    private UserCacheManger userCacheManger;
    @Autowired
    private VoiceChatService voiceChatService;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private PushService pushService;
    @Autowired
    private VoiceChatCacheManger voiceChatCacheManger;
    @Autowired
    private MsgCounterService msgCounterService;
    @Autowired
    private UserDoNotDisturbManager userDoNotDisturbManager;
    @Autowired
    private UserIsTurnOnDoNotDisturbService turnOnDoNotDisturbService;

    @Override
    public boolean doExecute(ForwardMessage data) {
        doSendMessage(data.getImMessage(), data.getClientUserId());
        return true;
    }

    @Override
    public String getConsumerType() {
        return ConsumerTypeConstant.VOICE_CHAT.getName();
    }

    /**
     * 给好友发消息
     *
     * @param data 消息
     */
    private void doSendMessage(ImMessage data, Long toId) {
        // 好友离线直接推送信息，在线转发消息
        Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(toId);
        OnlineDevice onlineDevice = OnlineDevice.of(serverIp);
        boolean isOnline = onlineDevice != OnlineDevice.NONE;
        if (isOnline) {
            if (callHandlerManger.handlingVoiceAndVideoBusyLine(data, serverIp)) {
                //判断好友用户在哪台服务器上
                producerManger.sendForwardMsgToClient(toId, data, serverIp.get(DeviceType.MOBILE));
                if (data.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_AGREE_VOICE_REQUEST
                        || data.getMessageType() == IMConstants.VOICE_TO_MESSAGE_TYPE_AGREE_VIDEO_REQUEST) {
                    String content = data.getContent();
                    JSONObject jsonObject = JSONObject.parseObject(content);
                    String orderNumber = jsonObject.getString("orderNumber");
                    voiceChatService.updateStartTime(orderNumber);
                }
            }

        } else {
            //判斷用戶是否開啓免打擾
            boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
            if (!doNotDisturb) {
                log.info("用户：{}不在线,转离线推送", toId);
                if (callHandlerManger.handlingVoiceAndVideoBusyLine(data, serverIp)) {
                    if (msgCounterService.isPush(data)) {
                        // 推送
                        producerManger.sendNotice(toId, data, pushService.getPushCustom(data));
                    }
                }
            }
        }
        // 处理离线音视频
        callHandlerManger.handlingP2pOfflineVoiceAndVideo(data, isOnline);
        // 更新角标
        if (msgCounterService.updateVoiceChatCount(data)) {
            msgCounterService.saveMsgCounter(data, toId, isOnline);
            if (isOnline) {
                int sessionCount = voiceChatCacheManger.getSessionCount(toId);
                ImMessage message = msgCounterService.voiceMsgCountNotice(toId, sessionCount);
                producerManger.sendForwardMsgToClient(toId, message, serverIp.get(DeviceType.MOBILE));
            }
        }
    }

}
