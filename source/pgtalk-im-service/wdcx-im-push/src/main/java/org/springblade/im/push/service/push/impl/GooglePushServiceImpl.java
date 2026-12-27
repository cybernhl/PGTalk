package org.springblade.im.push.service.push.impl;

import com.alibaba.fastjson.JSONObject;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.service.push.IPushService;
import org.springblade.im.push.util.ApnsUtil;
import org.springblade.im.push.util.FireBaseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Tyd
 * @date 2021/03/16 15:41
 */
@Slf4j
@Service("googlePushService")
public class GooglePushServiceImpl implements IPushService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private FireBaseUtil fireBaseUtil;

    @Autowired
    private DtpExecutor asyncTaskExecutor;

    @Autowired
    private ApnsUtil apnsUtil;

    private final int GROUP_LIMIT = 500;

    @Override
    public List<String> singlePush(Long userId, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        String pushToken = bladeStringRedis.hGet(IMConstants.FCM_TOKENS_ANDROID_DEVICE, String.valueOf(userId));
        if (StringUtils.isNotBlank(pushToken)) {
            String messageType = params.get("messageType");
            String isChina = params.get("isChina");
            if ((IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST == Integer.parseInt(messageType)
                    || IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST == Integer.parseInt(messageType)
            ) && !Boolean.parseBoolean(isChina)) {
                String voipToken = bladeStringRedis.hGet(IMConstants.VOIP_TOKENS_IOS_DEVICE, String.valueOf(userId));
                if (StringUtils.isNotBlank(voipToken)) {
                    log.info("開始推送VOIP====" + userId);
                    asyncTaskExecutor.execute(() -> apnsUtil.sendNotice(params, voipToken));
                    return result;
                }
            }
            log.info("開始谷歌推送====" + userId);
            asyncTaskExecutor.execute(() -> {
                Map<String, Integer> map = calculateBadge(Lists.newArrayList(userId.toString()));
                fireBaseUtil.pushSingle(pushToken, params.get("title"), params.get("body"), map.getOrDefault(userId.toString(), 1), params);
            });
        } else {
            if (userId > 0) {
                result.add(String.valueOf(userId));
            }
        }
        return result;
    }

    @Override
    public List<String> multiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        List<String> list = bladeStringRedis.hmGet(IMConstants.FCM_TOKENS_ANDROID_DEVICE, offlineUser);
        List<String> pushUsers = new ArrayList<>();
        Map<String, String> pushTokens = new HashMap<>();
        for (int i = 0; i < list.size(); i++) {
            String pushToken = list.get(i);
            String userId = offlineUser.get(i);
            if (StringUtils.isBlank(pushToken)) {
                result.add(userId);
            } else {
                pushUsers.add(userId);
                pushTokens.put(userId, pushToken);
            }
        }
        if (pushTokens.size() > 0) {
            List<List<String>> totalList = Lists.partition(pushUsers, GROUP_LIMIT);
            for (List<String> userIds : totalList) {
                asyncTaskExecutor.execute(() -> {
                    log.info("開始谷歌分批推送====" + JSONObject.toJSONString(userIds));
                    Map<String, Integer> badgeMap = calculateBadge(userIds);
                    fireBaseUtil.sendMulticastMessage(params.get("title"), params.get("body"), userIds, pushTokens, badgeMap, params);
                });
            }
        }
        return result;
    }

    @Override
    public List<String> batchMultiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        String androidToken;
        Map<String, String> tokenMap = bladeStringRedis.hGetAll(IMConstants.FCM_TOKENS_ANDROID_DEVICE);
        List<String> pushUsers = new ArrayList<>();
        for (Map.Entry<String,String> entry: tokenMap.entrySet()) {
            String userId = entry.getKey();
            androidToken = entry.getValue();
            if (offlineUser.contains(userId) && StringUtils.isNotBlank(androidToken)) {
                pushUsers.add(userId);
            }
        }
        Set<String> set = tokenMap.keySet();
        for (String userId: offlineUser) {
            if (!set.contains(userId)) {
                result.add(userId);
            }
        }
        if (pushUsers.size() > 0) {
            List<List<String>> totalList = Lists.partition(pushUsers, GROUP_LIMIT);
            for (List<String> userIds : totalList) {
                asyncTaskExecutor.execute(() -> {
                    log.info("開始谷歌分批推送====" + JSONObject.toJSONString(userIds));
                    Map<String, Integer> badgeMap = calculateBadge(userIds);
                    fireBaseUtil.sendMulticastMessage(params.get("title"), params.get("body"), userIds, tokenMap, badgeMap, params);
                });
            }
        }
        return result;
    }

    public Map<String, Integer> calculateBadge(List<String> targets) {
        long startTime = System.currentTimeMillis();
        Map<String, Integer> clientMap = new ConcurrentHashMap<>();
        String offline = RedisConstant.SESSIONS_;
        List<Object> list = bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<List<String>>) connection -> {
            StringRedisConnection conn = (StringRedisConnection) connection;
            targets.forEach(item -> conn.hVals(offline.concat(item)));
            return null;
        });
        for (int i = 0; i < targets.size(); i++) {
            String userId = targets.get(i);
            List<String> badgeSum = (List<String>) list.get(i);
            int sum = badgeSum.stream().mapToInt(Func::toInt).sum();
            sum = sum == 0 ? 1 : sum;
            log.info("用戶：{}, 角標：{}", userId, sum);
            clientMap.put(userId, sum);
        }
        log.info("处理角标耗时==={}" , System.currentTimeMillis() - startTime);
        return clientMap;
    }
}
