/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.agora.token.RtcTokenBuilder;
import org.springblade.im.config.AgoraConfig;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.vo.LiveRoomVO;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 包装类,返回视图层所需的字段
 *
 * @author Tyd
 * @since 2020-03-18
 */
public class LiveRoomWrapper extends BaseEntityWrapper<LiveRoom, LiveRoomVO>  {

	public static LiveRoomWrapper build() {
		return new LiveRoomWrapper();
 	}

	private static BladeStringRedis bladeStringRedis;

	private static AgoraConfig agoraConfig;

	private static BladeStringRedis getBladeStringRedis() {
		if (bladeStringRedis == null) {
			bladeStringRedis = SpringUtil.getBean(BladeStringRedis.class);
		}
		return bladeStringRedis;
	}

	private static AgoraConfig getAgoraConfig() {
		if (agoraConfig == null) {
			agoraConfig = SpringUtil.getBean(AgoraConfig.class);
		}
		return agoraConfig;
	}

	@Override
	public LiveRoomVO entityVO(LiveRoom liveRoom) {
		LiveRoomVO liveRoomVO = Objects.requireNonNull(BeanUtil.copy(liveRoom, LiveRoomVO.class));
		liveRoomVO.setToken(buildRtcToken(liveRoom.getUserId(), RtcTokenBuilder.Role.Role_Subscriber));
		return liveRoomVO;
	}

	/**
	 * RTC授权
	 *
	 * @param anchorId
	 * @return
	 */
	private String buildRtcToken(long anchorId, RtcTokenBuilder.Role role) {
		try {
			String key = "LiveRtcToken:" + anchorId + StringPool.COLON + "21501";
			String userToken = getBladeStringRedis().get(key);
			if (Func.isNotBlank(userToken)) {
				return userToken;
			}
			RtcTokenBuilder token = new RtcTokenBuilder();
			String result = token.buildTokenWithUserAccount(getAgoraConfig().getAppId(), getAgoraConfig().getAppCertificate(),
				String.valueOf(anchorId), "21501", role, 0);
			getBladeStringRedis().setEx(key, result, TimeUnit.HOURS.toSeconds(23));
			return result;
		} catch (Exception e) {
			return "";
		}
	}

}
