package org.springblade.im.push.service.push.impl;

import com.alibaba.fastjson.JSONObject;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.service.push.IPushService;
import org.springblade.im.push.util.JpushUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author Tyd
 * @date 2021/03/16 15:41
 */
@Slf4j
@Service("jiGuangPushService")
public class JiGuangPushServiceImpl implements IPushService {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private JpushUtil jpushUtil;

    @Autowired
    private DtpExecutor asyncTaskExecutor;

    @Override
    public List<String> singlePush(Long userId, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        /*String jPushToken = bladeStringRedis.hGet(IMConstants.JPUSH_TOKENS_DEVICE, String.valueOf(userId));
        if (StringUtils.isNotBlank(jPushToken)) {
            log.info("開始极光推送====" + userId);
            String[] targets = {userId.toString()};
			jpushUtil.jPushAll(params, targets);
        } else {
            if (userId > 0) {
                result.add(String.valueOf(userId));
            }
        }*/
        asyncTaskExecutor.execute(() -> {
            log.info("開始极光推送====" + userId);
            String[] targets = {userId.toString()};
            jpushUtil.jPushAll(params, targets);
        });
        return result;
    }

    @Override
    public List<String> multiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        /*List<String> list = bladeStringRedis.hmGet(IMConstants.JPUSH_TOKENS_DEVICE, offlineUser);
        List<String> resultList = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            String userId = list.get(i);
            if (StringUtils.isBlank(userId)) {
                result.add(offlineUser.get(i));
            } else {
                resultList.add(offlineUser.get(i));
            }
        }*/
        /*if (resultList.size() > 0) {
            String[] targets = resultList.toArray(new String[0]);
            log.info("開始极光推送====" + JSONObject.toJSONString(resultList));
            jpushUtil.jPushAll(params, targets);
        }*/
        asyncTaskExecutor.execute(() -> {
            List<String[]> totalTargetList = groupBy(offlineUser, GROUP_LIMIT);
            for (String[] targets: totalTargetList) {
                log.info("開始极光推送====" + JSONObject.toJSONString(targets));
                jpushUtil.jPushAll(params, targets);
            }
        });
        return result;
    }

    @Override
    public List<String> batchMultiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        List<String> list = Lists.newLinkedList();
        String jPushToken;
        Map<String, String> tokenMap = bladeStringRedis.hGetAll(IMConstants.JPUSH_TOKENS_DEVICE);
        for (Map.Entry<String,String> entry: tokenMap.entrySet()) {
            String userId = entry.getKey();
            jPushToken = entry.getValue();
            if (offlineUser.contains(userId) && StringUtils.isNotBlank(jPushToken)) {
                list.add(userId);
            }
        }
        Set<String> set = tokenMap.keySet();
        for (String userId: offlineUser) {
            if (!set.contains(userId)) {
                result.add(userId);
            }
        }
        asyncTaskExecutor.execute(() -> {
            List<String[]> totalTargetList = groupBy(new ArrayList<>(list), GROUP_LIMIT);
            for (String[] targets: totalTargetList) {
                log.debug("官方推送集合:{}", Func.toJson(targets));
                jpushUtil.jPushAll(params, targets);
            }
        });
        return result;
    }
}
