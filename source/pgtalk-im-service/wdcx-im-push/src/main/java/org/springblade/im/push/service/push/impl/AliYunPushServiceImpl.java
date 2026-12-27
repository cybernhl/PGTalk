package org.springblade.im.push.service.push.impl;

import com.alibaba.fastjson.JSON;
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
import org.springblade.im.push.util.AliYunPushUtil;
import org.springblade.im.push.util.ApnsUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.StringRedisConnection;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Tyd
 * @date 2021/03/16 15:44
 */
@Slf4j
@Service("aliYunPushService")
public class AliYunPushServiceImpl implements IPushService {

    @Autowired
    private BladeStringRedis bladeStringRedis;

	@Autowired
	private ApnsUtil apnsUtil;

	@Autowired
	private AliYunPushUtil aliYunPushUtil;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

    @Override
    public List<String> singlePush(Long userId, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        String iosToken = bladeStringRedis.hGet(IMConstants.ALI_YUN_TOKENS_DEVICE, String.valueOf(userId));
        String messageType = params.get("messageType");
        String isChina = params.get("isChina");
        if ((IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST == Integer.parseInt(messageType) || IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST == Integer.parseInt(messageType))
                && !Boolean.parseBoolean(isChina)) {
            String voipToken = bladeStringRedis.hGet(IMConstants.VOIP_TOKENS_IOS_DEVICE, String.valueOf(userId));
            if (StringUtils.isNotBlank(voipToken)) {
				apnsUtil.sendNotice(params, voipToken);
            } else {
                result.add(userId.toString());
            }
            return result;
        }
        if (StringUtils.isNotBlank(iosToken)) {
            log.info("開始阿里云推送====" + userId);
            Map<String, Integer> map = calculateBadge(new String[]{userId.toString()});
            log.info("開始阿里云推送角标====" + JSON.toJSONString(map));
			aliYunPushUtil.pushSingle(params, map, userId.toString());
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
        List<String> list = bladeStringRedis.hmGet(IMConstants.ALI_YUN_TOKENS_DEVICE, offlineUser);
        List<String> resultList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            String userId = list.get(i);
            if (StringUtils.isBlank(userId)) {
                result.add(offlineUser.get(i));
            } else {
                resultList.add(offlineUser.get(i));
            }
        }
        if (resultList.size() > 0) {
            String[] targets = resultList.toArray(new String[resultList.size()]);
            log.info("開始阿里云推送====" + JSONObject.toJSONString(resultList));
            Map<String, Integer> map = calculateBadge(targets);
            log.info("開始阿里云推送角标====" + JSON.toJSONString(map));
			aliYunPushUtil.pushBatch(params, map, targets);
        }
        return result;
    }

    @Override
    public List<String> batchMultiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        List<String> list = Lists.newLinkedList();
        String aliToken;
        Map<String, String> tokenMap = bladeStringRedis.hGetAll(IMConstants.ALI_YUN_TOKENS_DEVICE);
        for (Map.Entry<String,String> entry: tokenMap.entrySet()) {
            String userId = entry.getKey();
            aliToken = entry.getValue();
            if (offlineUser.contains(userId) && StringUtils.isNotBlank(aliToken)) {
                list.add(aliToken);
            }
        }
        Set<String> set = tokenMap.keySet();
        for (String userId: offlineUser) {
            if (!set.contains(userId)) {
                result.add(userId);
            }
        }
        if (list.size() > 0) {
            log.info("開始阿里云推送====" + JSONObject.toJSONString(list));
            List<String[]> totalList = groupBy(list, GROUP_LIMIT);
            for (String[] targets: totalList) {
                asyncTaskExecutor.execute(() -> {
                    log.info("阿里云分批推送===={}", Arrays.toString(targets));
                    Map<String, Integer> map = calculateBadge(targets);
                    aliYunPushUtil.pushBatch(params, map, targets);
                });
            }
        }
        return result;
    }

    public Map<String, Integer> calculateBadge(String[] targets) {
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
