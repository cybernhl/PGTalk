package org.springblade.im.connnection.controller;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 離線
 *
 * @author Tyd
 * @date 2022/05/12 16:28
 */
@Slf4j
@RestController
public class OfflineController {

    @Autowired
    private BladeStringRedis bladeStringRedis;

    @Autowired
    private MsgManager msgManager;

    public static final List<String> offlineReadSessions = new ArrayList<>();

    @GetMapping("refreshOfflineReadMsg")
    public String refreshOfflineReadMsg() {
        String pattern = RedisConstant.READ_MSG_OFFLINE + "*";
        Set<String> offlineReadSessionList = msgManager.getScanKeySet(pattern, 10000);
        Map<String, Set<String>> result = new HashMap<>();
        for (String key : offlineReadSessionList) {
            String[] array = Func.toStrArray(StringPool.COLON,key);
            String userId = RedisConstant.READ_MSG_OFFLINE_USER + array[1];
            String destId = array[2];
            boolean containsKey = result.containsKey(userId);
            if (containsKey) {
                Set<String> userIds = result.get(userId);
                userIds.add(destId);
            } else {
                Set<String> list = new HashSet<>();
                list.add(destId);
                result.put(userId, list);
            }
        }
        bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<Object>) connection -> {
            StringRedisConnection conn = (StringRedisConnection) connection;
            result.forEach((key, value) -> conn.sAdd(key, value.toArray(new String[0])));
            return null;
        });
        return "success";
    }

    @GetMapping("offlineMsgListCount")
    public String offlineMsgListCount() {
        return "當前隊列數量：" + offlineReadSessions.size();
    }

    @GetMapping("scanOfflineMsgList")
    public String scanOfflineMsgList() {
        String pattern = RedisConstant.OFFLINE_NOTICE + "*";
        Set<String> offlineReadSessionList = msgManager.getScanKeySet(pattern, 10000);
        Set<String> list = offlineReadSessionList.stream()
                .map(s -> s.substring(s.lastIndexOf("_") + 1))
                .collect(Collectors.toSet());
        offlineReadSessions.addAll(list);
        return "success";
    }

    @GetMapping("cleanOfflineMsgList")
    public String cleanOfflineMsgList(@RequestParam(defaultValue = "30") Integer day, @RequestParam(defaultValue = "100") Integer pageSize) {
        Date now = DateUtils.now();
        Date expiration = DateUtils.minusDays(now, day);
        for (int i = 0; i < pageSize; i++) {
            String key = offlineReadSessions.get(i);
            Long userId = Func.toLong(offlineReadSessions.get(i));
            clean(userId, expiration);
            offlineReadSessions.remove(key);
        }
        return "success";
    }

    @GetMapping("cleanOfflineMsgByUserId")
    public String cleanOfflineMsgList(@RequestParam(defaultValue = "30") Integer day, @RequestParam Long userId) {
        Date now = DateUtils.now();
        Date expiration = DateUtils.minusDays(now, day);
        clean(userId, expiration);
        offlineReadSessions.remove(userId.toString());
        return "success";
    }

    private void clean(Long userId, Date expiration) {
        List<String> list = msgManager.getOfflineNoticeList(userId);
        String jsonStr = "";
        ImMessage msg = null;
        log.info("當前清理用戶：{}, 離線消息數量: {}", userId, list.size());
        for (int i = list.size() - 1; i >= 0; i--) {
            jsonStr = list.get(i);
            msg = JSONObject.parseObject(jsonStr, ImMessage.class);
            //  已经读的通知直接清除
            String noticeCache = msgManager.getOfflineNoticeMsg(userId, msg.getMsgId());
            if (StringUtils.isBlank(noticeCache)) {
                bladeStringRedis.rPop(RedisConstant.OFFLINE_NOTICE + userId);
                log.info("用戶：{}, 清理離線消息: {}", userId, Func.toJson(msg));
                continue;
            }
            if (!MessageUtils.saveOfflineNoticeType(msg.getMessageType())) {
                msgManager.removeOfflineNotice(userId, msg.getMsgId());
                log.info("用戶：{}, 清理離線消息: {}", userId, Func.toJson(msg));
                continue;
            }
            if (expiration.getTime() > msg.getSendTime()) {
                msgManager.removeOfflineNotice(userId, msg.getMsgId());
                bladeStringRedis.rPop(RedisConstant.OFFLINE_NOTICE + userId);
                log.info("用戶：{}, 清理離線消息: {}", userId, Func.toJson(msg));
            }
        }
    }

}
