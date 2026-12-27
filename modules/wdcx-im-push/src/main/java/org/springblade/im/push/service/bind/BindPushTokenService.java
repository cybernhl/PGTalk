package org.springblade.im.push.service.bind;


import org.springblade.im.common.tool.consant.IMConstants;

public interface BindPushTokenService {

	String PROD = "prod";


	default String getTopic(String profile) {
		String topic;
		if (PROD.equals(profile)) {
			topic = IMConstants.PUSH_ALL_USER_NOTICE_TOPIC;
		} else {
			topic = IMConstants.PUSH_ALL_USER_NOTICE_TOPIC + "_" + profile.toUpperCase();
		}
		return topic;
	}

	/**
	 * 绑定前操作
	 *
	 * @param userId
	 */
	void bindBefore(Long userId, Integer device);

	void bind(Long userId, String pushToken, Integer device);

	void bind(Long userId, String pushToken, String otherToken, Integer device);

	void unBind(Long userId, String pushToken, Integer device);
}
