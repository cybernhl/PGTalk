package org.springblade.im.push.service.bind.impl;

import com.google.api.client.util.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.cache.PushDeviceCacheManger;
import org.springblade.im.push.service.bind.BindPushTokenService;
import org.springblade.im.push.util.FireBaseUtil;
import org.springblade.im.push.util.JpushUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Tyd
 * @date 2021/03/17 18:33
 */
@Slf4j
@Service("pushServerBindPushTokenService")
public class PushServerBindPushTokenServiceImpl implements BindPushTokenService {

    @Autowired
    private PushDeviceCacheManger deviceCacheManger;

    @Autowired
    private JpushUtil jpushUtil;

	@Autowired
	private FireBaseUtil fireBaseUtil;

    @Autowired
    private Environment environment;

	@Autowired
	private BladeStringRedis bladeStringRedis;

    private String getActiveProfiles() {
        return environment.getActiveProfiles()[0];
    }

    @Override
    public void bindBefore(Long userId, Integer device) {
        // 移除airship
        bladeStringRedis.hDel(IMConstants.AIRSHIP_TOKENS_IOS_DEVICE, String.valueOf(userId));
        // 移除VOIP
        bladeStringRedis.hDel(IMConstants.VOIP_TOKENS_IOS_DEVICE, String.valueOf(userId));
        // 移除阿里云
        bladeStringRedis.hDel(IMConstants.ALI_YUN_TOKENS_DEVICE, String.valueOf(userId));

        if (device == 1) {
            deviceCacheManger.deletePushServerToken(userId, 0);
        } else {
            deviceCacheManger.deletePushServerToken(userId, 1);
        }

        // 移除谷歌
        String googleToken = bladeStringRedis.hGet(IMConstants.FCM_TOKENS_ANDROID_DEVICE, String.valueOf(userId));
        if (Func.isNotBlank(googleToken)) {
            String topic = getTopic(getActiveProfiles());
            List<String> list = Lists.newArrayList();
            list.add(googleToken);
			fireBaseUtil.cancelTopic(list, topic);
            bladeStringRedis.hDel(IMConstants.FCM_TOKENS_ANDROID_DEVICE, String.valueOf(userId));
        }

        // 移除极光
        String jPushToken = bladeStringRedis.hGet(IMConstants.JPUSH_TOKENS_DEVICE, String.valueOf(userId));
        if (StringUtils.isNotBlank(jPushToken)) {
            String topic = getTopic(getActiveProfiles());
            jpushUtil.removeTags(userId.toString(), jPushToken, device, topic);
            bladeStringRedis.hDel(IMConstants.JPUSH_TOKENS_DEVICE, String.valueOf(userId));
        }
    }

    @Override
    public void bind(Long userId, String pushToken, Integer device) {
        bindBefore(userId, device);
        if (Func.isNotBlank(pushToken)) {
            deviceCacheManger.setPushServerToken(userId, device, pushToken);
            log.info("用户:{}, Token: {} PushServer绑定成功", userId, pushToken);
        }
    }

	@Override
	public void bind(Long userId, String pushToken, String otherToken, Integer device) {

	}

	@Override
    public void unBind(Long userId, String pushToken, Integer device) {
        String userToken = deviceCacheManger.getPushServerToken(userId, device);
        if (!Func.isAnyBlank(pushToken, userToken) && pushToken.equals(userToken)) {
            deviceCacheManger.deletePushServerToken(userId, device);
        }
    }
}
