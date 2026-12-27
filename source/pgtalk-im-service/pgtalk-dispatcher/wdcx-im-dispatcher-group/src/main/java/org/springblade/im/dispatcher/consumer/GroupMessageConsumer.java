package org.springblade.im.dispatcher.consumer;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.cache.user.UserDoNotDisturbManager;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.common.mq.constant.RabbitConstant;
import org.springblade.common.mq.entity.ForwardMessage;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.dispatcher.service.GroupService;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.push.common.BaseForwardMsgConsumer;
import org.springblade.im.push.common.ConsumerTypeConstant;
import org.springblade.im.push.common.OnlineDevice;
import org.springblade.im.push.producer.ProducerManger;
import org.springblade.im.push.service.CallHandlerManger;
import org.springblade.im.push.service.SyncChatHandlerManager;
import org.springblade.im.push.service.UserCacheManger;
import org.springblade.im.push.service.UserIsTurnOnDoNotDisturbService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 群组消息队列
 *
 * @author Tyd
 * @date 2021/06/07 11:45
 */
@Slf4j
@RabbitListener(queues = RabbitConstant.QUEUE_MSG_FROM_GROUP)
@Component
public class GroupMessageConsumer extends BaseForwardMsgConsumer {

    @Autowired
    private GroupService groupService;
    @Autowired
    private CallHandlerManger callHandlerManger;
    @Autowired
    private UserCacheManger userCacheManger;
    @Autowired
    private UserRedisMap userRedisMap;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private MsgManager msgManager;
    @Autowired
    private PushService pushService;
    @Autowired
    private SyncChatHandlerManager syncChatHandlerManager;
    @Autowired
    private MsgCounterService msgCounterService;
    @Autowired
    private UserDoNotDisturbManager userDoNotDisturbManager;
    @Autowired
    private UserIsTurnOnDoNotDisturbService turnOnDoNotDisturbService;

    @Override
    public boolean doExecute(ForwardMessage forwardMessage) throws IOException, InterruptedException {
        ImMessage data = forwardMessage.getImMessage();
        if (singleMsg(data.getMessageType())) {
            doSendSingleMsg(data, forwardMessage.getClientUserId());
        } else {
            doSendBroadcastMsg(forwardMessage.getImMessage());
        }
        return true;
    }

    @Override
    public String getConsumerType() {
        return ConsumerTypeConstant.GROUP.name();
    }

    private boolean singleMsg(Integer messageType) {
        List<Integer> list = Arrays.asList(
                IMConstants.MSG_TYPE_TRANSFER_BACK, // 转账退回
                IMConstants.MSG_TYPE_REDPACKET_BACK, // 红包退回
                IMConstants.MSG_TYPE_TRANSFER_REC, // 确认转账
                IMConstants.MSG_TYPE_RECEIVE_RED_NOTICE, // 红包被领取
                IMConstants.MSG_TYPE_RED_FINISHED, // 红包被抢光
                IMConstants.MSG_TYPE_APPLY_USER_JOIN_GROUP_SUCCESS_NOTICE // 通知入群申请人成功进群
        );
        return list.contains(messageType);
    }

    private void doSendSingleMsg(ImMessage data, long toId) {
        Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(toId);
        OnlineDevice onlineDevice = OnlineDevice.of(serverIp);
        boolean isOnline = onlineDevice != OnlineDevice.NONE;
        if (isOnline) {
            //判断用户在哪台服务器上
            producerManger.sendForwardMsgToAllClient(toId, data, serverIp);
            if (onlineDevice == OnlineDevice.WEB) {
                String sessionObj = data.getDestId() + "-" + data.getFromType();
                msgManager.incrSyncCount(toId, sessionObj);
            }
        } else {
            boolean isGroup = IMConstants.MSG_FROM_GROUP == data.getFromType();
            String receiveTip = "";
            if (isGroup) {
                Map<String, Object> groupInfo = groupService.getGroupInfo(toId, data.getDestId());
                receiveTip = groupInfo.containsKey("receiveTip") ? groupInfo.get("receiveTip").toString() : "1";
            }
            //判斷用戶是否開啓免打擾
            boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
            if (!doNotDisturb) {
                log.info("用户：{}不在线,转离线推送，", toId);
                if (isGroup && StringUtils.equals(receiveTip, "1")) {
                    producerManger.sendNotice(toId, data, pushService.getPushCustom(data));
                }
            }
        }
        log.info("用户：{}不在线,消息存儲  發送人：{} ,目標用戶:{}", toId, data.getFromId(), toId);
        msgCounterService.saveMsgCounter(data, toId, isOnline);
    }


    private void doSendBroadcastMsg(ImMessage data) throws IOException, InterruptedException {
        StopWatch stopWatch = new StopWatch("群组消息");
        stopWatch.start("获取分组组员缓存");
        List<Map<String, Object>> list = groupService.getAllMemberFromCache(data.getDestId());
        stopWatch.stop();

        // 处理群组多人语音视频
        callHandlerManger.handlingGroupOfflineVoiceAndVideo(data);
        List<String> pushUsersOffline = Lists.newLinkedList();
        List<Long> offlineUsers = Lists.newLinkedList();
        List<String> set = new ArrayList<>();
        List<Long> userIdList = new ArrayList<>();
        for (Map<String, Object> map : list) {
            long userId = Long.parseLong(map.get("userId").toString());
            set.addAll(userRedisMap.getUserIpKey(userId));
            userIdList.add(userId);
        }

        stopWatch.start("获取分组组员在线缓存");
        List<String> result = stringRedisTemplate.opsForValue().multiGet(set);
        stopWatch.stop();
        if (result == null || result.isEmpty()) {
            log.error("获取群成员在线状态失败：{}", data);
            return;
        }
        //刪選出開啓勿擾模式的
        List<Long> userList = userDoNotDisturbManager.getAllUserTime(userIdList);

        boolean isVoiceMsg = MessageUtils.isMultipleVoiceCalls(data.getMessageType());
        List<Long> callUserIds = new ArrayList<>();
        if (isVoiceMsg) {
            JSONObject jsonObject = JSONObject.parseObject(data.getContent());
            JSONArray invite = jsonObject.getJSONArray("invite");
            callUserIds = invite.toJavaList(Long.class);
        }

        stopWatch.start("在线转发消息");
        // 若是群组转账自己发的消息也要收到
        boolean isSelfReceive = IMConstants.MSG_TYPE_TRANSFER == data.getMessageType();
        for (int i = 0; i < list.size(); i++) {
            Map<String, Object> user = list.get(i);
            long userId = Long.parseLong(user.get("userId").toString());
            String receiveTip = user.getOrDefault("receiveTip", "1").toString();
            boolean isSend = data.getFromId() != userId;
            if (isSelfReceive) {
                isSend = true;
            }
            if (isSend) {
                int first = i * 2;
                int second = first + 1;
                String mobile = result.get(first);
                String web = result.get(second);
                boolean offline = StringUtils.isBlank(mobile) && StringUtils.isBlank(web);
                if (offline) {
                    if (!userList.contains(userId) && StringUtils.equals(receiveTip, "1")) {
                        if (!isVoiceMsg || callUserIds.contains(userId)) {
                            log.info("转发时用户：{}已不在线,转离线推送", userId);
                            pushUsersOffline.add(String.valueOf(userId));
                        }
                    }
                    offlineUsers.add(userId);
                } else {
                    if (StringUtils.isNotBlank(mobile)) {
                        producerManger.sendForwardMsgToClient(userId, data, mobile);
                    }
                    if (StringUtils.isNotBlank(web)) {
                        producerManger.sendForwardMsgToWeb(userId, data, web);
                    }
                    // 同步WEB端收到的在线消息到手机端
                    if (StringUtils.isBlank(mobile) && StringUtils.isNotBlank(web)) {
                        String sessionObj = data.getDestId() + "-" + data.getFromType();
                        msgManager.incrSyncCount(userId, sessionObj);
                    }
                    msgCounterService.saveMsgCounter(data, userId, true);
                }
            }
        }
        stopWatch.stop();

        stopWatch.start("离线存储");
        msgCounterService.saveGroupOfflineMsgCounter(data, offlineUsers);
        if (pushUsersOffline.size() > 0) {
            Map<String, String> custom = pushService.getPushCustom(data);
            custom.put("offlineUser", JSONObject.toJSONString(pushUsersOffline));
            producerManger.sendNotice(0L, data, custom);
        }
        stopWatch.stop();

        // 同步自己发的消息到其他设备
        syncChatHandlerManager.doSendOtherDeviceMsg(data);

        log.info(stopWatch.prettyPrint());
    }
}
