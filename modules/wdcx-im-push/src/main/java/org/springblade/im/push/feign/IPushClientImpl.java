package org.springblade.im.push.feign;

import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.tool.api.R;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.push.dto.PushBindDTO;
import org.springblade.im.push.service.bind.BindPushTokenService;
import org.springblade.im.push.service.bind.factory.BindPushTokenFactory;
import org.springblade.im.push.util.FireBaseUtil;
import org.springblade.im.push.util.JpushUtil;
import org.springblade.im.push.util.PushServerUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;
import java.util.Objects;

/**
 * @author Tyd
 * @date 2021/04/29 17:02
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class IPushClientImpl implements IPushClient {

	@Autowired
	private BindPushTokenFactory bindPushTokenFactory;

	@Autowired
	private Environment environment;

	@Autowired
	private JpushUtil jpushUtil;

	@Autowired
	private FireBaseUtil fireBaseUtil;

	@Autowired
	private PushServerUtil pushServerUtil;

	@Override
	public R bind(PushBindDTO dto) {
		String pushToken = dto.getPushToken();
		Integer pushType = dto.getPushType();
		Long userId = dto.getUserId();
		Integer device = dto.getDevice();
		String otherToken = dto.getOtherToken();
		BindPushTokenService bindPushTokenService = bindPushTokenFactory.getBindPushTokenService(pushType);
		if (Objects.nonNull(bindPushTokenService)) {
			if (StringUtils.isNotBlank(otherToken)) {
				bindPushTokenService.bind(userId, pushToken, otherToken, device);
			} else {
				bindPushTokenService.bind(userId, pushToken, device);
			}
		}
		return R.status(true);
	}

	@Override
	public R unBind(PushBindDTO dto) {
		String pushToken = dto.getPushToken();
		Integer pushType = dto.getPushType();
		Long userId = dto.getUserId();
		Integer device = dto.getDevice();
		BindPushTokenService bindPushTokenService = bindPushTokenFactory.getBindPushTokenService(pushType);
		if (Objects.nonNull(bindPushTokenService)) {
			bindPushTokenService.unBind(userId, pushToken, device);
		}
		return R.status(true);
	}

	@Override
	public R sendBroadcastNotification(Map<String, String> params) {
		String prod = "prod";
		String profile = environment.getActiveProfiles()[0];
		String topic;
		if(prod.equals(profile)){
			topic = IMConstants.PUSH_ALL_USER_NOTICE_TOPIC;
		} else {
			topic = IMConstants.PUSH_ALL_USER_NOTICE_TOPIC + "_" + profile.toUpperCase();
		}
		fireBaseUtil.sendTopicMessage(topic, params);
		jpushUtil.jPushAllUser(topic, params, false);
		pushServerUtil.pushAllNotice(params);
		return R.status(true);
	}
}
