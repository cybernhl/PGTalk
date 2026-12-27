package org.springblade.im.dispatcher.handler;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springblade.im.dispatcher.handler.base.SysMsgHandler;
import org.springblade.im.dispatcher.service.GroupService;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.push.service.UserIsTurnOnDoNotDisturbService;
import org.springblade.im.push.producer.ProducerManger;
import org.springblade.im.push.service.ChatHandlerManager;
import org.springblade.im.push.service.SyncChatHandlerManager;
import org.springblade.im.push.service.UserCacheManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 群组系统消息处理
 *
 * @author Tyd
 */
@Slf4j
@Service("groupSysMsgHandler")
public class GroupSysMsgHandler implements SysMsgHandler {

    @Autowired
    private PushService pushService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private GroupService groupService;

    @Autowired
    private SyncChatHandlerManager syncChatHandlerManager;

    @Autowired
    private UserCacheManger userCacheManger;

    @Autowired
    private ChatHandlerManager chatHandlerManager;

    @Autowired
    private MsgCounterService msgCounterService;

    @Autowired
    private UserIsTurnOnDoNotDisturbService turnOnDoNotDisturbService;

    @Override
    public void messageProcessing(long toId, ImMessage data) {
        try {
            // 同步到到其他端
            syncChatHandlerManager.doSendOtherDeviceMsg(data);
            // 通知自己的其他设备退出群组
            if (data.getMessageType() == IMConstants.MSG_TYPE_QUIT_GROUP) {
                Map<DeviceType, String> fromServerIp = userCacheManger.getOnlineServerIp(data.getFromId());
                chatHandlerManager.sendForwardMsgAndGetOnline(data.getFromId(), data, fromServerIp);
            }
            long beginTime = System.currentTimeMillis();
            List<Map<String, Object>> list = groupService.getAllMemberFromCache(data.getDestId());
            log.info("系统通知获取分组组员缓存耗时：" + (System.currentTimeMillis() - beginTime));
            // 若是群组转让自己发的消息也要收到
            List<String> pushUsersOffline = Lists.newLinkedList();
            for (Map<String, Object> map : list) {
                long userId = Long.parseLong(map.get("userId").toString());
                if (IMConstants.MESSAGE_GROUP_FORBIDDEN == data.getMessageType() || IMConstants.MESSAGE_GROUP_FORBIDDEN_CANCEL == data.getMessageType()) {
                    int role = map.get("role") != null ? Integer.parseInt(map.get("role").toString()) : 3;
                    if (role != 3) {
                        continue;
                    }
                    // 处理禁言
                    data = differenceProcessMuteMessage(data, map);
                }
                Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(userId);
                boolean isOnline = !serverIp.isEmpty();
                if (isOnline) {
                    //判断用户在哪台服务器上
                    chatHandlerManager.sendForwardMsgAndGetOnline(userId, data, serverIp);
                } else {
                    //判斷用戶是否開啓免打擾
                    boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
                    if (!doNotDisturb){
                        log.debug("发送系统通知时用户：{}已不在线,转离线推送", userId);
                        pushUsersOffline.add(String.valueOf(userId));
                    }
                }
                msgCounterService.saveMsgCounter(data, userId, isOnline);
            }

            if (IMConstants.NOTICE_OF_GROUP_OUT == data.getMessageType()) {
                // TODO 群成员被移除, 需单独处理
                differenceProcessSysOtherMessage(data, toId);
            } else {
                if (pushUsersOffline.size() > 0) {
                    Map<String, String> custom = pushService.getPushCustom(data);
                    custom.put("offlineUser", JSONObject.toJSONString(pushUsersOffline));
                    producerManger.sendNotice(0L, data, custom);
                }
            }

            log.info("群组消息分发耗时：" + (System.currentTimeMillis() - beginTime));

        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private ImMessage differenceProcessMuteMessage(ImMessage data, Map<String, Object> map) {
        if (IMConstants.MESSAGE_GROUP_FORBIDDEN_CANCEL == data.getMessageType()) {
            String silence = Optional.ofNullable(map.get("silence")).map(Object::toString).orElse("");
            if (StringUtils.isNotBlank(silence) && !"0".equals(silence)) {
                String content = data.getContent();
                JSONObject jsonObject = JSONObject.parseObject(content);
                jsonObject.put("silenceTime", silence);
                data.setContent(jsonObject.toJSONString());
                return data;
            }
        }
        return data;
    }

    private void differenceProcessSysOtherMessage(ImMessage data, long toId) {
        //判断用户在哪台服务器上
        Map<DeviceType, String> serverIp = userCacheManger.getOnlineServerIp(toId);
        boolean isOnline = !serverIp.isEmpty();
        // 好友离线直接推送信息，在线转发消息
        if (isOnline) {
            //判断用户在哪台服务器上
            chatHandlerManager.sendForwardMsgAndGetOnline(toId, data, serverIp);
        } else {
            //判斷用戶是否開啓免打擾
            boolean doNotDisturb = turnOnDoNotDisturbService.isTurnOnDoNotDisturb(toId);
            if (!doNotDisturb){
                log.info("用户：{}不在线,转离线推送", toId);
                producerManger.sendNotice(toId, data, pushService.getPushCustom(data));
            }
        }
        msgCounterService.saveMsgCounter(data, toId, isOnline);
    }

    @Override
    public boolean isMessageStrategy(Integer messageType) {
        return MessageUtils.sysGroupMessageType(messageType);
    }

}
