package org.springblade.im.push.service.push.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.service.push.IPushService;
import org.springblade.im.push.util.PushServerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 自建推送
 * @author Tyd
 * @date 2021/03/16 15:44
 */
@Slf4j
@Service("pushServerPushService")
public class PushServerPushServiceImpl implements IPushService {

    @Autowired
    private BladeStringRedis bladeStringRedis;

	@Autowired
	private PushServerUtil pushServerUtil;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

    @Override
    public List<String> singlePush(Long userId, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        String androidPushToken = bladeStringRedis.hGet(IMConstants.PUSH_SERVER_TOKENS_Android_DEVICE, String.valueOf(userId));
        String iosPushToken = bladeStringRedis.hGet(IMConstants.PUSH_SERVER_TOKENS_IOS_DEVICE, String.valueOf(userId));
        if (StringUtils.isAllBlank(androidPushToken, iosPushToken)) {
            if (userId > 0) {
                result.add(String.valueOf(userId));
            }
        } else {
            log.info("開始PushServer推送====" + userId);
            Map<String, Integer> map = calculateBadge(Lists.newArrayList(userId.toString()));
            log.info("PushServer推送角标====" + JSON.toJSONString(map));
            boolean isAndroid = Func.isNotBlank(androidPushToken);
            String token = isAndroid ? androidPushToken : iosPushToken;
            Integer device = isAndroid ? 1 : 0;
            pushServerUtil.pushSingleNotice(userId, Func.toInt(map.get(userId.toString()), 1), token, device , params);
        }
        return result;
    }

    @Override
    public List<String> multiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        String fromType = params.get("fromType");
        String groupId;
        if (IMConstants.MSG_FROM_OFFICIAL == Func.toInt(fromType) || IMConstants.MSG_FROM_ANNOUNCEMENT == Func.toInt(fromType)) {
            groupId = params.get("fromId");
        } else {
            groupId = params.get("destId");
        }
        List<String> androidPushTokenList = bladeStringRedis.hmGet(IMConstants.PUSH_SERVER_TOKENS_Android_DEVICE, offlineUser);
        List<String> iosPushTokenList = bladeStringRedis.hmGet(IMConstants.PUSH_SERVER_TOKENS_IOS_DEVICE, offlineUser);
        List<String> resultList = new ArrayList<>();
        List<String> userIds = new ArrayList<>();
        for (int i = 0; i < offlineUser.size(); i++) {
            String androidToken = androidPushTokenList.get(i);
            String iosToken = iosPushTokenList.get(i);
            if (StringUtils.isAllBlank(androidToken, iosToken)) {
                result.add(offlineUser.get(i));
            } else {
                String token = Func.isNotBlank(androidToken) ? androidToken : iosToken;
                userIds.add(offlineUser.get(i));
                resultList.add(token);
            }
        }
        if (resultList.size() > 0) {
            log.info("開始PushServer推送====" + JSONObject.toJSONString(userIds));
            Map<String, Integer> map = calculateBadge(userIds);
            List<Integer> badges = new ArrayList<>();
            for (String userId : userIds) {
                badges.add(map.getOrDefault(userId, 1));
            }
            log.info("PushServer推送角标====" + JSON.toJSONString(map));
            pushServerUtil.pushMultiplayerNotice(groupId, resultList, badges, params);
        }
        return result;
    }

    @Override
    public List<String> batchMultiplayerPush(List<String> offlineUser, Map<String, String> params) {
        return multiplayerPush(offlineUser, params);
    }

    public Map<String, Integer> calculateBadge(List<String> targets) {
        long startTime = System.currentTimeMillis();
        Map<String, Integer> clientMap = new ConcurrentHashMap<>();
        String offline = RedisConstant.SESSIONS_;
        bladeStringRedis.getRedisTemplate().executePipelined((RedisCallback<String>) connection -> {
            StringRedisConnection conn = (StringRedisConnection) connection;
            for (String target : targets) {
                List<String> list = conn.hVals(offline.concat(target));
                clientMap.put(target, list.stream().mapToInt(Func::toInt).sum());
            }
            return null;
        });
        log.info("处理角标耗时==={}" , System.currentTimeMillis() - startTime);
        return clientMap;
    }
}
