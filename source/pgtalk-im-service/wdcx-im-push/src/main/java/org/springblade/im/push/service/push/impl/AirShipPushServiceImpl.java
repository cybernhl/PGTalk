package org.springblade.im.push.service.push.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.util.AirShipUtil;
import org.springblade.im.push.util.ApnsUtil;
import org.springblade.im.push.service.push.IPushService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author Tyd
 * @date 2021/03/16 15:44
 */
@Slf4j
@Service("airShipPushService")
public class AirShipPushServiceImpl implements IPushService {

    @Autowired
    private BladeStringRedis bladeStringRedis;

    @Autowired
    private AirShipUtil airShipUtil;

    @Autowired
    private ApnsUtil apnsUtil;

    @Override
    public List<String> singlePush(Long userId, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        String iosToken = bladeStringRedis.hGet(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE, String.valueOf(userId));
        String messageType = params.get("messageType");
        String isChina = params.get("isChina");
        if ((IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST == Integer.parseInt(messageType)
                || IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST == Integer.parseInt(messageType)
        )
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
            log.info("開始AirShip推送====" + userId);
            airShipUtil.pushIOS(params, userId.toString());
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
        List<String> list = bladeStringRedis.hmGet(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE, offlineUser);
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
            log.info("開始AirShip推送====" + JSONObject.toJSONString(resultList));
            airShipUtil.pushIOS(params, targets);
        }
        return result;
    }

    @Override
    public List<String> batchMultiplayerPush(List<String> offlineUser, Map<String, String> params) {
        List<String> result = Lists.newLinkedList();
        List<String> list = Lists.newLinkedList();
        String iosToken;
        Map<String, String> tokenMap = bladeStringRedis.hGetAll(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE);
        for (Map.Entry<String, String> entry : tokenMap.entrySet()) {
            String userId = entry.getKey();
            iosToken = entry.getValue();
            if (offlineUser.contains(userId) && StringUtils.isNotBlank(iosToken)) {
                list.add(iosToken);
            }
        }
        Set<String> set = tokenMap.keySet();
        for (String userId : offlineUser) {
            if (!set.contains(userId)) {
                result.add(userId);
            }
        }
        if (list.size() > 0) {
            log.info("開始AirShip推送====" + JSONObject.toJSONString(list));
            List<String[]> totalList = groupBy(list, GROUP_LIMIT);
            for (String[] targets : totalList) {
                log.info("AirShip分批推送===={}", Arrays.toString(targets));
                airShipUtil.pushIOS(params, targets);
            }

        }
        return result;
    }
}
