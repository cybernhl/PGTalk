package org.springblade.im.push.util;

import cn.jiguang.common.resp.APIConnectionException;
import cn.jiguang.common.resp.APIRequestException;
import cn.jiguang.common.resp.DefaultResult;
import cn.jpush.api.JPushClient;
import cn.jpush.api.device.TagAliasResult;
import cn.jpush.api.push.CIDResult;
import cn.jpush.api.push.PushResult;
import cn.jpush.api.push.model.Options;
import cn.jpush.api.push.model.Platform;
import cn.jpush.api.push.model.PushPayload;
import cn.jpush.api.push.model.audience.Audience;
import cn.jpush.api.push.model.notification.AndroidNotification;
import cn.jpush.api.push.model.notification.IosAlert;
import cn.jpush.api.push.model.notification.IosNotification;
import cn.jpush.api.push.model.notification.Notification;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.model.vo.PushResultVO;
import org.springblade.im.push.conf.JpushConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * @author azx
 * 极光推送
 */
@Slf4j
@Component
public class JpushUtil {

    private JpushConfig jpushConfig;

    private JPushClient jpushClient;

    @Autowired
	private BladeLogger bladeLogger;

    public JpushUtil(JpushConfig jpushConfig) {
        if (jpushConfig != null) {
			this.jpushConfig = jpushConfig;
			jpushClient = new JPushClient(jpushConfig.getMasterSecret(), jpushConfig.getAppKey());
        }
    }

    /**
     * 推送所有平台
     *
     * @param target
     */
    public void jPushAll(Map<String, String> params, String... target) {
		Date now = DateUtil.now();
		PushPayload pushPayload = buildPushPayload(params, target);
		int fromType = Integer.parseInt(params.get("fromType"));
		try {
			PushResult pushResult = jpushClient.sendPush(pushPayload);
			String result = JSONObject.toJSONString(pushResult);
			log.info("极光推送结果：{}", result);
			if (IMConstants.MSG_FROM_P2P == fromType) {
				bladeLogger.info(target[0] + "-JPush", JSONObject.toJSONString(PushResultVO.build(params, now, result)));
			}
        } catch (APIConnectionException e) {
            log.error("极光推送失败：{}------userId={}", e.getMessage(), Arrays.toString(target));
			if (IMConstants.MSG_FROM_P2P == fromType) {
				bladeLogger.error(target[0] + "-JPush", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
			}
        } catch (APIRequestException e) {
            log.error("极光推送失败：{}------userId={}", e.getErrorMessage(), Arrays.toString(target));
			if (IMConstants.MSG_FROM_P2P == fromType) {
				bladeLogger.error(target[0] + "-JPush", JSONObject.toJSONString(PushResultVO.build(params, now, e.getMessage())));
			}
        }
    }

    private PushPayload buildPushPayload(Map<String, String> params, String... target) {
        String title = params.get("title");
        String body = params.get("body");
        boolean isChina = Boolean.valueOf(params.get("isChina"));
        int messageType = Integer.parseInt(params.get("messageType"));
        IosAlert alert = IosAlert.newBuilder().setTitleAndBody(title, null, body).build();
        String iosSound, androidSound;
        PushPayload pushPayload;

		JsonObject intent = new JsonObject();
		intent.addProperty("url", "intent:#Intent;component=com.fbs.im.pgTalk/com.fbs.im.pgTalk.uis.activities.StartActivity;end");

        if ((messageType == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST || messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST) && ! isChina) {
            androidSound = "music_callin";
            pushPayload = PushPayload.newBuilder()
                    .setPlatform(Platform.android_ios())
                    .setAudience(Audience.alias(target))
                    .setNotification(Notification.newBuilder()
                            .setAlert("")
                            .addPlatformNotification(AndroidNotification.newBuilder()
                                    .setAlert(body)
                                    .setTitle(title)
                                    .addCustom("sound", androidSound)
									.setIntent(intent)
                                    .addExtras(params).build())
                            .addPlatformNotification(IosNotification.newBuilder()
									.setMutableContent(true)
//                                    .setContentAvailable(true)
                                    .disableBadge()
                                    .build())
                            .addPlatformNotification(VoipNotification.newBuilder()
                                    .setTitle(title)
                                    .setExtras(params).build())
                            .build())
                    .setOptions(Options.newBuilder().setApnsProduction(jpushConfig.getIsProd()).build())
                    .build();

        } else if (messageType == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST
				|| messageType == IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST
				|| messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST
				|| messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST) {
            iosSound = "music_CallInMAX.caf";
            androidSound = "music_callin";
            pushPayload = PushPayload.newBuilder()
                    .setPlatform(Platform.android_ios())
                    .setAudience(Audience.alias(target))
                    .setNotification(Notification.newBuilder()
                            .setAlert(body)
                            .addPlatformNotification(AndroidNotification.newBuilder()
                                    .setAlert(body)
                                    .setTitle(title)
                                    .addCustom("sound", androidSound)
                                    .addExtras(params)
									.setIntent(intent)
									.build())
                            .addPlatformNotification(IosNotification.newBuilder()
                                    .setAlert(alert)
//                                    .setContentAvailable(true)
									.setMutableContent(true)
                                    .addExtras(params)
                                    .setSound(iosSound)
									.autoBadge()
                                    .build())
                            .build())
                    .setOptions(Options.newBuilder().setApnsProduction(jpushConfig.getIsProd()).build())
                    .build();
        } else {
            iosSound = "happy";
            androidSound = "";
            pushPayload = PushPayload.newBuilder()
                    .setPlatform(Platform.android_ios())
                    .setAudience(Audience.alias(target))
                    .setNotification(Notification.newBuilder()
                            .setAlert(body)
                            .addPlatformNotification(AndroidNotification.newBuilder()
                                    .setTitle(title)
                                    .addCustom("sound", androidSound)
									.setIntent(intent)
                                    .addExtras(params).build())
                            .addPlatformNotification(IosNotification.newBuilder()
                                    .setAlert(alert)
                                    .addExtras(params)
									.setMutableContent(true)
//                                    .setContentAvailable(true)
                                    .setSound(iosSound)
                                    .autoBadge()
                                    .build())
                            .build())
                    .setOptions(Options.newBuilder().setApnsProduction(jpushConfig.getIsProd()).build())
                    .build();
        }
        return pushPayload;
    }

    public void getTagAlias(String regId) {
        try {
            TagAliasResult result = jpushClient.getDeviceTagAlias(regId);
            log.info(result.alias);
            log.info(result.tags.toString());
        } catch (APIConnectionException e) {
            log.error("Connection error. Should retry later. ", e);
        } catch (APIRequestException e) {
            log.error("Error response from JPush server. Should review and fix it. ", e);
            log.info("HTTP Status: " + e.getStatus());
            log.info("Error Code: " + e.getErrorCode());
            log.info("Error Message: " + e.getErrorMessage());
        }
    }

    public String getCidList(int count, String type) {
        String cid = "";
        try {
            if (StringUtils.isBlank(type)) {
                type = "push";
            }
            CIDResult cidResult = jpushClient.getCidList(count, type);
            cid = cidResult.cidlist.get(0);
            log.info("CID: " + cid);
        } catch (APIConnectionException e) {
            log.error("Connection error. Should retry later. ", e);
        } catch (APIRequestException e) {
            log.error("Error response from JPush server. Should review and fix it. ", e);
            log.info("HTTP Status: " + e.getStatus());
            log.info("Error Code: " + e.getErrorCode());
            log.info("Error Message: " + e.getErrorMessage());
        }
        return cid;
    }

    private Map<String, JsonObject> setThirdPartyChannel() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("distribution", "ospush");
        Map<String, JsonObject> map = Maps.newHashMap();
        map.put("xiaomi", jsonObject);
        map.put("huawei", jsonObject);
        map.put("meizu", jsonObject);
        map.put("fcm", jsonObject);
        map.put("oppo", jsonObject);
        map.put("vivo", jsonObject);
        return map;
    }

	public void handlingAliases(String userId, String token, Integer device) {
		try {
			// 先清除设备別名
			DefaultResult deleteAlias = jpushClient.deleteAlias(userId, "android,ios");
			log.info("用户：{}，设备：{}，RegId:{},移除別名結果：{}", userId, device, token, deleteAlias.isResultOK());
			Set<String> sets = Sets.newHashSet();
			DefaultResult result = jpushClient.updateDeviceTagAlias(token, userId, sets, sets);
			log.info("用户：{}，设备：{}，RegId:{},绑定別名結果：{}", userId, device, token, result.isResultOK());
		} catch (APIConnectionException e) {
			log.error("用户：{}，设备：{}，RegId:{}极光绑定连接失败：{}", userId, device, token, e.getMessage(), e);
		} catch (APIRequestException e) {
			log.error("用户：{}，设备：{}，RegId:{}极光绑定请求失败：{}", userId, device, token, e.getErrorMessage(), e);
		}
	}

	public void bindTags(String userId, String token, Integer device, String tags) {
		try {
			Set<String> sets = Sets.newHashSet();
			sets.add(tags);
			DefaultResult result = jpushClient.updateDeviceTagAlias(token, userId, sets, Sets.newHashSet());
			log.info("用户：{}，设备：{}，RegId:{},绑定标签結果：{}", userId, device, token, result.isResultOK());
		} catch (APIConnectionException e) {
			log.error("用户：{}，设备：{}，RegId:{}极光绑定标签连接失败：{}", userId, device, token, e.getMessage(), e);
		} catch (APIRequestException e) {
			log.error("用户：{}，设备：{}，RegId:{}极光绑定标签请求失败：{}", userId, device, token, e.getErrorMessage(), e);
		}
	}

	public void removeTags(String userId, String token, Integer device, String tags) {
		try {
			Set<String> sets = Sets.newHashSet();
			sets.add(tags);
			DefaultResult result = jpushClient.updateDeviceTagAlias(token, userId, Sets.newHashSet(), sets);
			log.info("用户：{}，设备：{}，RegId:{},移除标签結果：{}", userId, device, token, result.isResultOK());
		} catch (APIConnectionException e) {
			log.error("用户：{}，设备：{}，RegId:{}极光移除标签失败：{}", userId, device, token, e.getMessage(), e);
		} catch (APIRequestException e) {
			log.error("用户：{}，设备：{}，RegId:{}极光移除标签失败：{}", userId, device, token, e.getErrorMessage(), e);
		}
	}

	/**
	 * 推送平台所有用户
	 *
	 * @param target
	 * @param params
	 * @param isAll true 全网广播 false 标签广播
	 */
	public void jPushAllUser(String target, Map<String, String> params, boolean isAll) {
		PushPayload pushPayload = buildPushPayload(target, params, isAll);
		try {
			PushResult pushResult = jpushClient.sendPush(pushPayload);
			log.info("推送结果：{}", JSONObject.toJSONString(pushResult));
		} catch (APIConnectionException e) {
			log.error(e.getMessage(), e);
		} catch (APIRequestException e) {
			log.error("极光推送失败：{}", e.getErrorMessage(), e);
		}
	}

	private PushPayload buildPushPayload(String target, Map<String, String> params, boolean isAll) {
		String title = params.get("title");
		String body = params.get("body");
		IosAlert alert = IosAlert.newBuilder().setTitleAndBody(title, null, body).build();
		String iosSound = "happy";
		String androidSound = "";
		Audience audience;
		if (isAll) {
			audience = Audience.all();
		} else {
			audience = Audience.tag(target);
		}
		PushPayload pushPayload = PushPayload.newBuilder()
			.setPlatform(Platform.android_ios())
			.setAudience(audience)
			.setNotification(Notification.newBuilder()
				.setAlert(body)
				.addPlatformNotification(AndroidNotification.newBuilder()
					.setTitle(title)
					.addCustom("sound", androidSound)
					.addExtras(params).build())
				.addPlatformNotification(IosNotification.newBuilder()
					.setAlert(alert)
					.addExtras(params)
//					.setContentAvailable(true)
					.setSound(iosSound)
					.disableBadge()
					.build())
				.build())
			.setOptions(Options.newBuilder().setApnsProduction(jpushConfig.getIsProd()).build())
			.build();
		return pushPayload;
	}
}

