package org.springblade.im.dispatcher.handler;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.cache.msg.SystemNoticeCacheManager;
import org.springblade.common.cache.user.UserDoNotDisturbManager;
import org.springblade.common.cache.user.UserRedisMap;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.enums.SystemNoticeType;
import org.springblade.im.dispatcher.handler.base.SysMsgHandler;
import org.springblade.im.dispatcher.service.LiveService;
import org.springblade.im.dispatcher.service.MsgCounterService;
import org.springblade.im.dispatcher.service.PushService;
import org.springblade.im.push.producer.ProducerManger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 直播系统消息处理
 *
 * @author Tyd
 */
@Slf4j
@Service("liveRoomHandler")
public class LiveRoomHandler implements SysMsgHandler {

    @Autowired
    private LiveService liveService;
    @Autowired
    private PushService pushService;
    @Autowired
    private ProducerManger producerManger;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private UserRedisMap userRedisMap;
    @Autowired
    private MsgManager msgManager;
    @Autowired
    private MsgCounterService msgCounterService;
    @Autowired
    private SystemNoticeCacheManager systemNoticeCacheManager;
    @Autowired
    private UserDoNotDisturbManager userDoNotDisturbManager;

    @Override
    public void messageProcessing(long toId, ImMessage data) {
        try {
            log.info("发送主播:{}开播通知", data.getFromId());
            Set<String> liveFansCache = liveService.getLiveFansCache(data.getFromId());
            if (liveFansCache.size() == 0) {
                return;
            }
            List<String> set = new ArrayList<>();
            List<Long> userIdList = new ArrayList<>();
            for (String userIdStr : liveFansCache) {
                long userId = Long.parseLong(userIdStr);
                set.addAll(userRedisMap.getUserIpKey(userId));
                userIdList.add(userId);
            }
            List<String> result = stringRedisTemplate.opsForValue().multiGet(set);
            if (result == null || result.isEmpty()) {
                return;
            }
            List<Long> userList = userDoNotDisturbManager.getAllUserTime(userIdList);
            List<Long> pushUsersOffline = Lists.newLinkedList();
            int index = 0;
            for (String userIdStr : liveFansCache) {
                long userId = Long.parseLong(userIdStr);
                int first = index * 2;
                int second = first + 1;
                String mobile = result.get(first);
                String web = result.get(second);
                boolean offline = StringUtils.isBlank(mobile) && StringUtils.isBlank(web);
                data.setDestId(userId);
                if (offline) {
                    //判斷用戶是否開啓免打擾
                    if (!userList.contains(userId)){
                        log.info("转发主播开播通知时用户：{}已不在线,转离线推送", userId);
                        if (systemNoticeCacheManager.getSystemNoticeReceiveStatus(userId, SystemNoticeType.開播通知.getType())) {
                            pushUsersOffline.add(userId);
                        }
                    }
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
                }
                msgCounterService.saveMsgCounter(data, userId, !offline);
                index++;
            }
            if (pushUsersOffline.size() > 0) {
                Map<String, String> custom = pushService.getPushCustom(data);
                custom.put("offlineUser", JSONObject.toJSONString(pushUsersOffline));
                producerManger.sendNotice(0L, data, custom);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @Override
    public boolean isMessageStrategy(Integer messageType) {
        return IMConstants.MSG_TYPE_LIVE_OPEN_ROOM == messageType;
    }

}
