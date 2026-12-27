package org.springblade.im.push.cache;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author Tyd
 * @date 2020/12/08 10:58
 */
@Component
public class PushDeviceCacheManger {

	@Autowired
	private BladeStringRedis bladeStringRedis;

    public String getAirShipTokenIos(Long userId) {
        return bladeStringRedis.hGet(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE, userId.toString());
    }

    public void setAirShipTokenIos(Long userId, String token) {
        bladeStringRedis.hSet(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE, String.valueOf(userId), token);
    }

    public void deleteAirShipTokenIos(Long userId) {
        bladeStringRedis.hDel(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE, String.valueOf(userId));
    }

    public String getFCMAndroidTokenAndroid(Long userId) {
        return bladeStringRedis.hGet(IMConstants.FCM_TOKENS_ANDROID_DEVICE, String.valueOf(userId));
    }

    public void setFCMAndroidTokenAndroid(Long userId, String token) {
        bladeStringRedis.hSet(IMConstants.FCM_TOKENS_ANDROID_DEVICE, String.valueOf(userId), token);
    }

    public void deleteFCMAndroidTokenAndroid(Long userId) {
        bladeStringRedis.hDel(IMConstants.FCM_TOKENS_ANDROID_DEVICE, String.valueOf(userId));
    }

    public String getJPushToken(Long userId) {
        return bladeStringRedis.hGet(IMConstants.JPUSH_TOKENS_DEVICE, userId.toString());
    }

    public void deleteJPushToken(Long userId) {
        bladeStringRedis.hDel(IMConstants.JPUSH_TOKENS_DEVICE, String.valueOf(userId));
    }

    public String getAliYunToken(Long userId) {
        return bladeStringRedis.hGet(IMConstants.ALI_YUN_TOKENS_DEVICE, userId.toString());
    }

    public void deleteAliYunToken(Long userId) {
        bladeStringRedis.hDel(IMConstants.ALI_YUN_TOKENS_DEVICE, String.valueOf(userId));
    }

    public void setPushServerToken(Long userId, Integer device, String token) {
        String key;
        if (device == 0) {
            key = IMConstants.PUSH_SERVER_TOKENS_IOS_DEVICE;
        } else {
            key = IMConstants.PUSH_SERVER_TOKENS_Android_DEVICE;
        }
        bladeStringRedis.hSet(key, userId.toString(), token);
    }

    public String getPushServerToken(Long userId, Integer device) {
        String key;
        if (device == 0) {
            key = IMConstants.PUSH_SERVER_TOKENS_IOS_DEVICE;
        } else {
            key = IMConstants.PUSH_SERVER_TOKENS_Android_DEVICE;
        }
        return bladeStringRedis.hGet(key, userId.toString());
    }

    public void deletePushServerToken(Long userId, Integer device) {
        String key;
        if (device == 0) {
            key = IMConstants.PUSH_SERVER_TOKENS_IOS_DEVICE;
        } else {
            key = IMConstants.PUSH_SERVER_TOKENS_Android_DEVICE;
        }
        bladeStringRedis.hDel(key, String.valueOf(userId));
    }
}
