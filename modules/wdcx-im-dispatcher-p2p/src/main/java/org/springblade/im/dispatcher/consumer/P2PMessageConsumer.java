package org.springblade.im.dispatcher.consumer;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.model.FriendEnum;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.dispatcher.common.ServiceAccountInfo;
import org.springblade.im.dispatcher.service.FriendService;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.push.common.BaseForwardMsgConsumer;
import org.springblade.im.push.common.ConsumerTypeConstant;
import org.springblade.im.push.common.OnlineDevice;
import org.springblade.im.push.producer.ProducerManger;
import org.springblade.im.push.service.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * @author Tyd
 * @date 2021/06/07 15:06
 */
@Slf4j
@RabbitListener(queues = RabbitConstant.QUEUE_MSG_FROM_P2P)
@Component
public class P2PMessageConsumer extends BaseForwardMsgConsumer {

    @Autowired
    private UserCacheManger userCacheManger;
    @Autowired
    private CallHandlerManger callHandlerManger;
    @Autowired
    private FriendService friendService;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private PushService pushService;
    @Autowired
    private SyncChatHandlerManager syncChatHandlerManager;
    @Autowired
    private BladeStringRedis bladeStringRedis;
    @Autowired
    private MsgManager msgManager;
    @Autowired
    private MsgCounterService msgCounterService;
    @Autowired
    private FriendFromNameService friendFromNameService;
    @Autowired
    private UserIsTurnOnDoNotDisturbService turnOnDoNotDisturbService;

    @Override
    public boolean doExecute(ForwardMessage data) {
        processSingleChat(data.getImMessage());
        return true;
    }

    @Override
    public String getConsumerType() {
        return ConsumerTypeConstant.P2P.name();
    }

    private void processSingleChat(ImMessage data) {
        boolean check = MessageUtils.p2pMessageType(data.getMessageType());
        if (check) {
            // 发送给好友
            doSendFriendMsg(data);
        } else {
            long toId = data.getDestId();
            Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(toId);
            OnlineDevice onlineDevice = OnlineDevice.of(serverIp);
            boolean isOnline = onlineDevice != OnlineDevice.NONE;
            if (callHandlerManger.handlingVoiceAndVideoBusyLine(data, serverIp)) {
                if (isOnline) {
                    // 处理二维码收付款
                    data = friendService.processQrCodeTransfer(data);
                    //判断用户在哪台服务器上
                    producerManger.sendForwardMsgToAllClient(toId, data, serverIp);
                } else {
                    //判斷用戶是否開啓免打擾
                    boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
                    if (!doNotDisturb) {
                        log.info("用户：{}不在线,转离线推送", toId);
                        producerManger.sendNotice(toId, data, pushService.getPushCustom(data));
                    }
                }
                // 处理离线音视频
                callHandlerManger.handlingP2pOfflineVoiceAndVideo(data, isOnline);
                msgCounterService.saveMsgCounter(data, toId, isOnline);
            }
        }
        // 同步自己的消息到其他设备端
        syncChatHandlerManager.doSendOtherDeviceMsg(data);
        // 处理客服消息
        long startTime = System.currentTimeMillis();
        sendServiceAutomaticResponseMsg(data);
        log.info("处理客服消息耗时 ：{}", System.currentTimeMillis() - startTime);
    }

    /**
     * 发送客服自动回复消息
     *
     * @author Tyd
     * @date 2020-08-17 19:52
     */
    private void sendServiceAutomaticResponseMsg(ImMessage data) {
        if (IMConstants.MSG_TYPE_READED == data.getMessageType()) {
            return;
        }
        String serviceCheck = friendService.serviceCheck(data.getDestId());
        if (StringUtils.isBlank(serviceCheck)) {
            return;
        }
        Long fromId = data.getFromId();

        Long toId = data.getDestId();

        String autoReplyContent = getAutoReplyContent(toId);

        if (StringUtils.isBlank(autoReplyContent)) {
            return;
        }

        ImMessage autoMsg = new ImMessage();
        autoMsg.setFromType(IMConstants.MSG_FROM_P2P);
        autoMsg.setMsgId(StringUtil.randomUUID());
        autoMsg.setMessageType(IMConstants.MSG_TYPE_EMOJI_YUN);
        autoMsg.setSendTime(System.currentTimeMillis());
        autoMsg.setContent(String.format("{\"msgType\":\"texttype\",\"MessageBubbleName\":\"\",\"msgString\":\"%s\"}", autoReplyContent));
        autoMsg.setDestId(fromId);

        ServiceAccountInfo serviceAccountInfo = JSONObject.parseObject(serviceCheck, ServiceAccountInfo.class);

        autoMsg.setFromId(serviceAccountInfo.getUserId());
        autoMsg.setFromName(serviceAccountInfo.getNickName());
        autoMsg.setImageIconUrl(serviceAccountInfo.getAvatar());
        // 轉雲端存儲
        producerManger.sendStoreMsgToCloud(autoMsg);

        // 转发消息
        Map<DeviceType, String> fromServerIp = userCacheManger.getOnlineServerIp(fromId);
        OnlineDevice fromOnlineDevice = OnlineDevice.of(fromServerIp);
        boolean isOnlineFrom = fromOnlineDevice != OnlineDevice.NONE;
        if (isOnlineFrom) {
            //判断用户在哪台服务器上
            producerManger.sendForwardMsgToAllClient(fromId, autoMsg, fromServerIp);
        } else {
            //判斷用戶是否開啓免打擾
            boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(fromId);
            if (!doNotDisturb){
                log.info("用户：{}不在线,转离线推送", fromId);
                producerManger.sendNotice(fromId, autoMsg, pushService.getPushCustom(autoMsg));
            }
        }
        log.info("用户：{}不在线,消息存儲  發送人：{} ,目標用戶:{}", toId,data.getFromId(),toId);
        msgCounterService.saveMsgCounter(autoMsg, fromId, isOnlineFrom);

        Map<DeviceType, String> toServerIp = userCacheManger.getOnlineServerIp(toId);
        OnlineDevice toOnlineDevice = OnlineDevice.of(toServerIp);
        boolean isOnlineTo = toOnlineDevice != OnlineDevice.NONE;
        if (!toServerIp.isEmpty()) {
            producerManger.sendForwardMsgToAllClient(toId, autoMsg, toServerIp);
        }
        msgCounterService.saveMsgCounter(autoMsg, toId, isOnlineTo);
    }

    /**
     * 获取自动回复内容
     *
     * @author Tyd
     * @date 2020-08-19 15:31
     */
    public String getAutoReplyContent(Long userId) {
        Date now = DateUtils.now();
        String configKey = RedisConstant.SERVICE_ACCOUNT_CONFIG.concat(userId.toString());
        Set<String> keys = bladeStringRedis.hKeys(configKey);
        String week = DateUtils.getWeekOfDate(now);
        for (String key : keys) {
            String[] split = StringUtils.split(key, "@");
            String weekDay = split[0];
            String sendTime = split[1];
            if (week.equals(weekDay) && DateUtils.isInTime(sendTime, now)) {
                return bladeStringRedis.hGet(configKey, key);
            }
        }
        return "";
    }

    /**
     * 给好友发消息
     *
     * @param data 消息
     */
    private void doSendFriendMsg(ImMessage data) {
        data.setFromName(friendFromNameService.getFromName(data.getDestId(), data.getFromId(), data.getFromName()));
        // 好友离线直接推送信息，在线转发消息
        long toId = data.getDestId();
        Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(toId);
        if (!callHandlerManger.handlingVoiceAndVideoBusyLine(data, serverIp)) {
            return;
        }
        OnlineDevice onlineDevice = OnlineDevice.of(serverIp);
        boolean isOnline = onlineDevice != OnlineDevice.NONE;
        if (isOnline) {
            //判断好友用户在哪台服务器上
            producerManger.sendForwardMsgToAllClient(toId, data, serverIp);
            // 同步WEB端收到的在线消息到手机端
            if (onlineDevice == OnlineDevice.WEB) {
                String sessionObj = data.getFromId() + "-" + data.getFromType();
                msgManager.incrSyncCount(toId, sessionObj);
            }
        } else {
            //判斷用戶是否開啓免打擾
            boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
            if (!doNotDisturb) {
                FriendEnum status = friendService.friendCheck(data.getFromId(), data.getDestId());
                if (status == FriendEnum.RECEIVE) {
                    log.info("用户：{}不在线,转离线推送", toId);
                    producerManger.sendNotice(toId, data, pushService.getPushCustom(data));
                }
            }
        }
        // 处理离线音视频
        callHandlerManger.handlingP2pOfflineVoiceAndVideo(data, isOnline);
        msgCounterService.saveMsgCounter(data, toId, isOnline);
    }
}
