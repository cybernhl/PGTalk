package org.springblade.im.connnection.common;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.common.tool.utils.MessageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 離線語音視頻處理
 *
 * @author Tyd
 * @date 2021/11/09 10:43
 */
@Slf4j
@Component
public class OfflineVoiceVideoHandler {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	/**
	 * 处理离线语音视频
	 *
	 * @author Tyd
	 * @date 2020/3/20 10:18
	 */
	public boolean handlingOfflineVoiceAndVideo(Long userId, ImMessage data) {
		String fromId = String.valueOf(data.getFromId());
		String destId = String.valueOf(data.getDestId());
		String voiceVideoKey;
		// 多人語音
		if (MessageUtils.isMultipleVoiceCalls(data.getMessageType())) {
			voiceVideoKey = "voice_video_" + userId;
		} else  {
			voiceVideoKey = "voice_video_" + destId;
		}
		String content = data.getContent();
		String[] split = content.split("_");
		if (split.length > 3) {
			String timestamp = split[3];
			String callCancelKey = "CallCancel:" + fromId + StringPool.COLON + destId;
			String timestampCache = bladeStringRedis.get(callCancelKey);
			if (Func.isNotBlank(timestamp) && timestamp.equals(timestampCache)) {
				log.info("{}撥打給{}通話已掛斷,不加入離線通話隊列", fromId, destId);
				bladeStringRedis.del(callCancelKey);
				return false;
			}
		}
		bladeStringRedis.hSet(voiceVideoKey, fromId  + StringPool.UNDERSCORE + data.getFromType(), JSONObject.toJSONString(data));
		bladeStringRedis.expire(voiceVideoKey, TimeUnit.MINUTES.toSeconds(1));
		return true;
	}
}
