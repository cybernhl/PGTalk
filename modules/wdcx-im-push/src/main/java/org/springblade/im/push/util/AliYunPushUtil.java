package org.springblade.im.push.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.mpaas.model.v20190821.PushMultipleRequest;
import com.aliyuncs.mpaas.model.v20190821.PushMultipleResponse;
import com.aliyuncs.mpaas.model.v20190821.PushSimpleRequest;
import com.aliyuncs.mpaas.model.v20190821.PushSimpleResponse;
import com.aliyuncs.profile.DefaultProfile;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.model.vo.PushResultVO;
import org.springblade.im.push.conf.AliYunPushConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 阿里云推送
 *
 * @author Tyd
 * @date 2021/03/15 18:11
 */
@Slf4j
@Component
public class AliYunPushUtil {

    private static IAcsClient client;

    private AliYunPushConfig aliYunPushConfig;

    @Autowired
    private BladeLogger bladeLogger;

    public AliYunPushUtil(AliYunPushConfig _aliYunPushConfig) {
        if (_aliYunPushConfig != null) {
			this.aliYunPushConfig = _aliYunPushConfig;
			DefaultProfile.addEndpoint("cn-hongkong", "mpaas", "mpaas.cn-hongkong.aliyuncs.com");
            DefaultProfile profile = DefaultProfile.getProfile(
                    "cn-hongkong",
                    _aliYunPushConfig.getAccessKeyId(),
                    _aliYunPushConfig.getSecretKey());
            client = new DefaultAcsClient(profile);
        }
    }

    public void pushSingle(Map<String, String> params, Map<String, Integer> badge, String... target) {
        Date now = DateUtil.now();
        PushSimpleRequest request = buildSinglePushRequest(params, badge, target);
        PushSimpleResponse response;
        int fromType = Integer.parseInt(params.get("fromType"));
        try {
            response = client.getAcsResponse(request);
            if (IMConstants.MSG_FROM_P2P == fromType) {
                bladeLogger.info(target[0] + "Ali", JSONObject.toJSONString(PushResultVO.build(params, now, response.getResultCode())));
            }
            log.info("阿里云推送状态码:{}, 推送结果:{}", response.getResultCode(), response.getResultMessage());
        } catch (ClientException e) {
            log.error("阿里云推送失败:{}", e.getMessage(), e);
            if (IMConstants.MSG_FROM_P2P == fromType) {
                bladeLogger.error(target[0] + "-Ali", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
            }
        }
    }

    private PushSimpleRequest buildSinglePushRequest(Map<String, String> params, Map<String, Integer> badge, String... target) {
        String title = params.get("title");
        String body = params.get("body");
        boolean isChina = Boolean.valueOf(params.get("isChina"));
        int messageType = Integer.parseInt(params.get("messageType"));
        String iosSound;
        PushSimpleRequest request = new PushSimpleRequest();
        if (((messageType == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST || messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST) && isChina) || messageType == IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST) {
            iosSound = "music_CallInMAX.mp3";
            request.setSilent(1L);
        } else {
            iosSound = "happy";
        }
        request.setAppId(aliYunPushConfig.getAppId());
        request.setWorkspaceId(aliYunPushConfig.getWorkspaceId());
        request.setTaskName(title);
        request.setTitle(title);
        request.setContent(body);
        request.setDeliveryType(3L);
        Map<String, String> extendedParam = new HashMap<String, String>();
        extendedParam.putAll(params);
        extendedParam.put("sound", iosSound);
        extendedParam.put("badge", badge.get(target[0]).toString());
        request.setExtendedParams(JSON.toJSONString(extendedParam));
        request.setExpiredSeconds(300L);
        Map<String,String> pushMap = new HashMap<String, String>();
        for (String userId : target) {
            pushMap.put(userId, UUID.randomUUID().toString());
        }
        request.setTargetMsgkey(JSON.toJSONString(pushMap));
        return request;
    }

    public void pushBatch(Map<String, String> params, Map<String, Integer> badge, String... target) {
        PushMultipleRequest request = buildBatchPushRequest(params, badge, target);
        PushMultipleResponse response;
        try {
            response = client.getAcsResponse(request);
            log.info("阿里云推送状态码:{}, 推送结果:{}", response.getResultCode(), response.getResultMessage());
        } catch (ClientException e) {
            log.error("阿里云推送失败:{}", e.getMessage(), e);
        }
    }

    private PushMultipleRequest buildBatchPushRequest(Map<String, String> params, Map<String, Integer> badge, String... target) {
        String title = params.get("title");
        String body = params.get("body");
        boolean isChina = Boolean.valueOf(params.get("isChina"));
        int messageType = Integer.parseInt(params.get("messageType"));
        String iosSound;
        PushMultipleRequest request = new PushMultipleRequest();
        if (((messageType == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST || messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST) && isChina) || messageType == IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST) {
            iosSound = "music_CallInMAX.mp3";
        } else {
            iosSound = "happy";
        }
        request.setAppId(aliYunPushConfig.getAppId());
        request.setWorkspaceId(aliYunPushConfig.getWorkspaceId());
        request.setDeliveryType(3L);
        request.setTaskName(title);
        request.setTemplateName("消息通知");
        List<PushMultipleRequest.TargetMsg> targetMsgs = new ArrayList<PushMultipleRequest.TargetMsg>();
        Map<String, String> templateKv = new HashMap<String, String>();
        templateKv.put("title", title);
        templateKv.put("content", body);
        Map<String, String> extendedParam = new HashMap<String, String>();
        extendedParam.putAll(params);
        String templateKeyValue = JSON.toJSONString(templateKv);
        PushMultipleRequest.TargetMsg targetMsg = null;
        for (String userId : target) {
            targetMsg = new PushMultipleRequest.TargetMsg();
            targetMsg.setTarget(userId);
            targetMsg.setMsgKey(UUID.randomUUID().toString());
            targetMsg.setTemplateKeyValue(templateKeyValue);
            extendedParam.put("badge", badge.get(userId).toString());
            targetMsg.setExtendedParams(JSON.toJSONString(extendedParam));
            targetMsgs.add(targetMsg);
        }
        request.setTargetMsgs(targetMsgs);
        request.setExpiredSeconds(600L);
        return request;
    }

    public static void main(String[] args) {

        DefaultProfile.addEndpoint("cn-hongkong", "mpaas", "mpaas.cn-hongkong.aliyuncs.com");
        DefaultProfile profile = DefaultProfile.getProfile(
                "cn-hongkong",
                "LTAI4G1Tbw1idG6dnTaZVHe7",
                "EpO6Qwzuhc8UCdHc0OAhh12Zz4BNeK");
        client = new DefaultAcsClient(profile);

        PushSimpleRequest request = new PushSimpleRequest();
        request.setAppId("ALIHK64EBB40160955");
        request.setWorkspaceId("default");
        request.setTaskName("测试");
        request.setTitle("title");
        request.setContent("body");
        request.setDeliveryType(3L);
        request.setExpiredSeconds(300L);
        Map<String, String> extendedParam = new HashMap<String, String>();
        extendedParam.put("badge", "1");
        request.setExtendedParams(JSON.toJSONString(extendedParam));
        Map<String,String> pushMap = new HashMap<String, String>();
        pushMap.put("10000104", UUID.randomUUID().toString());
        request.setTargetMsgkey(JSON.toJSONString(pushMap));
        PushSimpleResponse response;
        try {
            response = client.getAcsResponse(request);
            log.info("阿里云推送状态码:{}, 推送结果:{}", response.getResultCode(), response.getResultMessage());
        } catch (ClientException e) {
            log.error("阿里云推送失败:{}", e.getMessage(), e);
        }
    }
}
