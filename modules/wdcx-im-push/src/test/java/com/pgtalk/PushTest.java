package com.pgtalk;

import cn.jiguang.common.resp.APIConnectionException;
import cn.jiguang.common.resp.APIRequestException;
import cn.jpush.api.JPushClient;
import cn.jpush.api.device.AliasDeviceListResult;
import cn.jpush.api.device.OnlineStatus;
import cn.jpush.api.device.TagAliasResult;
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
import com.google.gson.JsonObject;
import org.junit.Test;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.im.push.conf.ApnsConfig;
import org.springblade.im.push.util.ApnsUtil;
import org.springblade.im.push.util.FireBaseUtil;

import java.util.Map;

/**
 * @author Tyd
 * @date 2021/04/29 17:11
 */
public class PushTest {

	@Test
	public void 绑定详情() {
		try {
			JPushClient jpushClient = new JPushClient("626531ddce8ef94fd447f77c", "ad67346e37f92e957ddd8ac5");
			AliasDeviceListResult aliasDeviceList = jpushClient.getAliasDeviceList("21912", "ios,android");
			TagAliasResult result = jpushClient.getDeviceTagAlias(aliasDeviceList.registration_ids.get(0));
			System.out.println(aliasDeviceList.registration_ids);
			System.out.println(result.alias);
			System.out.println(result.tags.toString());
			Map<String, OnlineStatus> status = jpushClient.getUserOnlineStatus(aliasDeviceList.registration_ids.get(0));
			for (Map.Entry<String, OnlineStatus> entry : status.entrySet()) {
				System.out.println(entry.getKey());
				System.out.println(entry.getValue().getOnline());
			}
		} catch (APIConnectionException e) {
			e.printStackTrace();
		} catch (APIRequestException e) {
			e.printStackTrace();
		}
	}

	@Test
	public void 推送测试() {
		JsonObject intent = new JsonObject();
		intent.addProperty("url", "intent:#Intent;component=com.fbs.im.pgTalk/com.fbs.im.pgTalk.uis.activities.StartActivity;end");

		PushPayload pushPayload = PushPayload.newBuilder()
				.setPlatform(Platform.android_ios())
				.setAudience(Audience.alias("90164176"))
				.setNotification(Notification.newBuilder()
						.setAlert("测试")
						.addPlatformNotification(AndroidNotification.newBuilder()
								.setTitle("测试")
								.setIntent(intent)
								.addCustom("sound", "test")
								.build())
						.addPlatformNotification(IosNotification.newBuilder()
								.setAlert(IosAlert.newBuilder().setTitleAndBody("测试", null, "测试").build())
								.autoBadge()
								.build())
						.build())
				.setOptions(Options.newBuilder()
						.setApnsProduction(true)
						.build())
				.build();
		JPushClient jpushClient = new JPushClient("626531ddce8ef94fd447f77c", "ad67346e37f92e957ddd8ac5");
		PushResult pushResult = null;
		try {
			pushResult = jpushClient.sendPush(pushPayload);
		} catch (APIConnectionException e) {
			e.printStackTrace();
		} catch (APIRequestException e) {
			e.printStackTrace();
		}
		System.out.println("极光推送结果：" + JSONObject.toJSONString(pushResult));
	}

	@Test
	public void voip推送() {
		ApnsConfig apnsConfig = new ApnsConfig();
		apnsConfig.setCredential("VoipPush.p12");
		apnsConfig.setPassword("pgtalk#168");
		apnsConfig.setTopic("com.FBS.NewsPGTalk.IM.voip");
		apnsConfig.setProduction("true");
		ApnsUtil apnsUtil = new ApnsUtil(apnsConfig);
		String voipToken = "0f6b08fd6c288261e57cb36fac3e68ac24c065f3e91c4f9afd8d4925135d1c8c";
		String content = "{\"isChina\":\"false\",\"messageType\":\"150\",\"fromType\":\"1\",\"destId\":\"10308360\",\"msgId\":\"f59411d9-9799-403a-ad14-201aa7059706\",\"title\":\"哟哟切克闹\",\"body\":\"[語音通話]\",\"imageIconUrl\":\"https://cdn.pgtalk.com/pgtalkcs/upload/20200916/1600224122419_59f632156982b73fd47a13133f1b9841.jpeg\",\"userId\":\"10000056\",\"content\":\"VoiceVideo_10000056_10308360_1669802418200\",\"sendTime\":\"1669802417907\"}";
		Map<String, Object> stringObjectMap = JsonUtil.toMap(content);
		Map<String, String> params = Maps.transformValues(stringObjectMap, String::valueOf);
		apnsUtil.sendNotice(params, voipToken);
	}

	@Test
	public void 谷歌推送() {
		System.setProperty("proxyHost", "192.168.2.55");
		System.setProperty("proxyPort", "7890");
		FireBaseUtil fireBaseUtil = new FireBaseUtil("sim");
		String token = "fmU0kmGgJEVStHogghMvgg:APA91bHZ2WkKAeNmgaqMh5G9w9bXR_Y-n4Ffpxa_ByBx3mEyphLibUBYmbFC__fVuveUtlyaRdx23bJxiFHVwtuEPKFopMsy_LVmnRa35sMimMvV160NZoU1yeMAk8fJWZ7bEv8R3RY-";
		String content = "{\"isChina\":\"true\",\"messageType\":\"34\",\"fromType\":\"1\",\"destId\":\"90164030\",\"msgId\":\"B9A043BC-8F27-4418-8984-DA155DEC8605\",\"title\":\"测试1144\",\"body\":\"您有一則新的訊息\",\"imageIconUrl\":\"https://cdn.pgtalk.com/pgtalkfz/upload/20220915/8E1109B3-C6B1-4B01-B451-9226667882ED.jpg\",\"userId\":\"90167256\",\"sendTime\":\"1673404516111\"}";
		Map<String, Object> stringObjectMap = JsonUtil.toMap(content);
		Map<String, String> params = Maps.transformValues(stringObjectMap, String::valueOf);
		fireBaseUtil.pushSingle(token, "測試", "1111", 1, params);
	}
}
