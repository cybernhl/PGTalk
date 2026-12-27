package org.springblade.im.push.util;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.Lists;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.push.conf.PushServerConfig;
import org.springblade.im.push.model.dto.PushServerDTO;
import org.springblade.im.push.model.vo.PushResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 自建推送工具类
 *
 * @author Tyd
 * @date 2021/06/29 9:29
 */
@Slf4j
@Component
public class PushServerUtil {

    @Autowired
    private PushServerConfig pushServerConfig;
    @Autowired
    private BladeLogger bladeLogger;

    public void pushSingleNotice(Long userId, Integer badge, String token, Integer device, Map<String, String> params) {
        Date now = DateUtil.now();
        try {
            String path = "/API/SendMessage.aspx";
            String url = pushServerConfig.getRequestUrl() + path;
            PushServerDTO pushServerDTO = buildSinglePushRequest(params, badge, token, device);
            HttpRequest.post(url).bodyJson(new Gson().toJson(pushServerDTO)).async()
                    .onFailed((request, e) -> {
                        log.error("PushServer推送失败:{}", e.getMessage(), e);
                        bladeLogger.error(userId + "-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, "推送失败")));
                    })
                    .onSuccessful(responseSpec -> {
                        String postJson = responseSpec.asString();
                        bladeLogger.info(userId + "-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, postJson)));
                    });
        } catch (Exception e) {
            log.error("PushServer推送失败:{}", e.getMessage(), e);
            bladeLogger.error(userId + "-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
        }
    }

    private PushServerDTO buildSinglePushRequest(Map<String, String> params, Integer badge, String token, Integer device) {
        String title = params.get("title");
        String body = params.get("body");
        boolean isChina = Boolean.valueOf(params.get("isChina"));
        int messageType = Integer.parseInt(params.get("messageType"));
        PushServerDTO request = new PushServerDTO();
        if (device == 0 && ((messageType == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST || messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST) && ! isChina)) {
            request.setType(1);
        } else {
            request.setType(0);
        }
        request.setApiKey(pushServerConfig.getAppKey());
        request.setTitle(title);
        request.setMessage(body);
        request.setBadge(badge);
        request.setClientTime(DateUtil.formatDateTime(DateUtils.minusHours(DateUtil.now(), 8)));
        request.setDeviceId(token);
        request.setCustomField(params);
        return request;
    }

    public void pushMultiplayerNotice(String groupId, List<String> tokenList, List<Integer> badgeList, Map<String, String> params) {
        Date now = DateUtil.now();
        try {
            String path = "/API/SendMessage.aspx";
            String url = pushServerConfig.getRequestUrl() + path;
            PushServerDTO pushServerDTO = buildMultiplayerPushRequest(tokenList, badgeList, params);
            HttpRequest.post(url).bodyJson(new Gson().toJson(pushServerDTO)).async()
                    .onFailed((request, e) -> {
                        log.error("PushServer推送失败:{}", e.getMessage(), e);
                        bladeLogger.error(groupId + "-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
                    })
                    .onSuccessful(responseSpec -> {
                        String postJson = responseSpec.asString();
                        log.info("PushServer推送成功:{}", postJson);
                        bladeLogger.info(groupId + "-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, postJson)));
                    });
        } catch (Exception e) {
            log.error("PushServer推送失败:{}", e.getMessage(), e);
            bladeLogger.error(groupId + "-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
        }
    }

    private PushServerDTO buildMultiplayerPushRequest(List<String> tokenList, List<Integer> badgeList, Map<String, String> params) {
        String title = params.get("title");
        String body = params.get("body");
        PushServerDTO request = new PushServerDTO();
        request.setType(0);
        request.setApiKey(pushServerConfig.getAppKey());
        request.setTitle(title);
        request.setMessage(body);
        request.setBadge(badgeList);
        request.setClientTime(DateUtil.formatDateTime(DateUtils.minusHours(DateUtil.now(), 8)));
        request.setDeviceId(tokenList);
        request.setCustomField(params);
        return request;
    }

    public void pushAllNotice(Map<String, String> params) {
        Date now = DateUtil.now();
        try {
            String path = "/API/SendMessage.aspx";
            String url = pushServerConfig.getRequestUrl() + path;
            PushServerDTO pushServerDTO = buildMultiplayerPushRequest(Lists.newArrayList(), Lists.newArrayList(), params);
            HttpRequest.post(url).bodyJson(new Gson().toJson(pushServerDTO)).async()
                    .onFailed((request, e) -> {
                        log.error("PushServer推送失败:{}", e.getMessage(), e);
                        bladeLogger.error("All-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
                    })
                    .onSuccessful(responseSpec -> {
                        String postJson = responseSpec.asString();
                        bladeLogger.info("All-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, postJson)));
                        log.info("PushServer推送成功:{}", postJson);
                    });
        } catch (Exception e) {
            log.error("PushServer推送失败:{}", e.getMessage(), e);
            bladeLogger.error("All-PushServer", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
        }
    }
}
