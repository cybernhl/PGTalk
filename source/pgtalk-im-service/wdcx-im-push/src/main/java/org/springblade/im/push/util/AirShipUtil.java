package org.springblade.im.push.util;

import com.urbanairship.api.channel.model.ChannelType;
import com.urbanairship.api.client.Response;
import com.urbanairship.api.client.UrbanAirshipClient;
import com.urbanairship.api.nameduser.NamedUserRequest;
import com.urbanairship.api.push.PushRequest;
import com.urbanairship.api.push.model.DeviceType;
import com.urbanairship.api.push.model.DeviceTypeData;
import com.urbanairship.api.push.model.PushPayload;
import com.urbanairship.api.push.model.PushResponse;
import com.urbanairship.api.push.model.audience.Selectors;
import com.urbanairship.api.push.model.notification.Notifications;
import com.urbanairship.api.push.model.notification.ios.IOSAlertData;
import com.urbanairship.api.push.model.notification.ios.IOSBadgeData;
import com.urbanairship.api.push.model.notification.ios.IOSDevicePayload;
import com.urbanairship.api.push.model.notification.ios.IOSSoundData;
import lombok.extern.slf4j.Slf4j;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.conf.AirShipConfig;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

/**
 * AirShip
 *
 * @author Tyd
 * @date 2020-11-19 20:35
 */
@Slf4j
@Component
public class AirShipUtil {

    private UrbanAirshipClient client;

	public AirShipUtil(AirShipConfig airShipConfig) {
		if (airShipConfig != null) {
			client =  UrbanAirshipClient.newBuilder()
				.setKey(airShipConfig.getAppKey())
				.setSecret(airShipConfig.getMasterSecret())
				.build();
		}
	}


    /**
     * ios推送
     *
     * @param params
     * @param target
     */
    public void pushIOS(Map<String, String> params, String... target) {
        PushPayload pushPayload = buildPushPayload(params, target);
        try {
            if (Objects.nonNull(pushPayload)) {
                PushRequest request = PushRequest.newRequest(pushPayload);
                Response<PushResponse> response = client.execute(request);
                log.info("AirShip推送结果：{}", response.toString());
            }
        } catch (Exception e) {
            log.error("AirShip推送失败：{}", e.getMessage(), e);
        }
    }

    private PushPayload buildPushPayload(Map<String, String> params, String... target) {
        String title = params.get("title");
        String body = params.get("body");
        boolean isChina = Boolean.valueOf(params.get("isChina"));
        int messageType = Integer.parseInt(params.get("messageType"));
        String iosSound;
        PushPayload pushPayload = null;
        if (((messageType == IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST || messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VOICE_REQUEST )&& isChina)
                || messageType == IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST
                || messageType == IMConstants.VOICE_TO_MESSAGE_TYPE_VIDEO_REQUEST) {
            iosSound = "music_CallInMAX.mp3";
        } else {
            iosSound = "happy";
        }
        IOSDevicePayload iosDevicePayload = IOSDevicePayload.newBuilder()
                .setTitle(title)
                .setAlert(IOSAlertData.newBuilder().setTitle(title).setBody(body).build())
                .addAllExtraEntries(params)
                .setBadge(IOSBadgeData.newBuilder().setType(IOSBadgeData.Type.INCREMENT).setValue(1).build())
                .setSoundData(IOSSoundData.newBuilder().setName(iosSound).build())
                .build();
        pushPayload = PushPayload.newBuilder()
                .setAudience(Selectors.namedUsers(target))
                .setNotification(Notifications.notification(iosDevicePayload))
                .setDeviceTypes(DeviceTypeData.of(DeviceType.IOS))
                .build();
        return pushPayload;
    }

    /**
     * 推送所有
     *
     * @param params
     */
    public void pushAll(Map<String, String> params) {
        PushPayload pushPayload = buildPushPayload(params);
        try {
            if (Objects.nonNull(pushPayload)) {
                PushRequest request = PushRequest.newRequest(pushPayload);
                Response<PushResponse> response = client.execute(request);
                log.info("AirShip推送结果：{}", response.toString());
            }
        } catch (Exception e) {
            log.error("AirShip推送失败：{}", e.getMessage(), e);
        }
    }

    private PushPayload buildPushPayload(Map<String, String> params) {
        String title = params.get("title");
        String body = params.get("body");
        String iosSound = "happy";
        IOSDevicePayload iosDevicePayload = IOSDevicePayload.newBuilder()
                .setTitle(title)
                .setAlert(IOSAlertData.newBuilder().setTitle(title).setBody(body).build())
                .addAllExtraEntries(params)
                .setBadge(IOSBadgeData.newBuilder().setType(IOSBadgeData.Type.INCREMENT).setValue(1).build())
                .setSoundData(IOSSoundData.newBuilder().setName(iosSound).build())
                .build();
        PushPayload pushPayload = PushPayload.newBuilder()
                .setAudience(Selectors.all())
                .setNotification(Notifications.notification(iosDevicePayload))
                .setDeviceTypes(DeviceTypeData.of(DeviceType.IOS))
                .build();
        return pushPayload;
    }

	public void processAirShipBind(String userId, String token, int device) {
		try {
			NamedUserRequest request = NamedUserRequest.newDisassociationRequest()
				.setChannel(token, ChannelType.IOS);
			Response<String> response = client.execute(request);
			log.info("用戶：{}，設備：{}，channelId:{},AirShip移除別名結果：{}", userId, device, token, response.getStatus());
			request = NamedUserRequest.newAssociationRequest()
				.setChannel(token, ChannelType.IOS)
				.setNamedUserId(userId);
			response = client.execute(request);
			log.info("用戶：{}，設備：{}，channelId:{},AirShip綁定別名結果：{}", userId, device, token, response.getStatus());
		} catch (IOException e) {
			log.error("用戶：{}，設備：{}，channelId:{}, AirShip綁定失敗：{}", userId, device, token, e.getMessage(), e);
		}
	}

	public void removeBind(String userId, String token, int device) {
		try {
			NamedUserRequest request = NamedUserRequest.newDisassociationRequest()
				.setChannel(token, ChannelType.IOS);
			Response<String> response = client.execute(request);
			log.info("用戶：{}，設備：{}，channelId:{},AirShip移除別名結果：{}", userId, device, token, response.getStatus());
		} catch (IOException e) {
			log.error("用戶：{}，設備：{}，channelId:{}, AirShip綁定失敗：{}", userId, device, token, e.getMessage(), e);
		}
	}
}

