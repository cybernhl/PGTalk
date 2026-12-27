package org.springblade.common.cache.voicechat;

import org.apache.commons.lang3.StringUtils;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 声聊缓存管理类
 *
 * @author azx
 * @date 2021/03/19 14:42
 */
@Component
public class VoiceChatCacheManger {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String business = "voice_chat:";
	public static final String start_msg = business + "offline:start_msg:";
	public static final String new_msg = business + "new_msg:";
	public static final String session_count = business + "session_count:";
	public static final String free_seconds = business + "freeSeconds";
	public static final String free_pop = business + "freePop";

	/**
	 * 批量更新
	 *
	 * @param userIdList 用户Id集合
	 * @param msgList    消息
	 */
	public void updateOfflineStartMsgBatch(List<Long> userIdList, List<String> msgList, Long voiceUserId) {
		Map<String, String> map = new HashMap<>();
		for (int i = 0; i < userIdList.size(); i++) {
			Long userId = userIdList.get(i);
			String msg = msgList.get(i);
			map.put(start_msg + userId + ":" + voiceUserId, msg);
		}
		bladeStringRedis.getValueOps().multiSet(map);
	}

	/**
	 * 已读
	 *
	 * @param userId 用户Id
	 */
	public void deleteOfflineStartMsg(Long userId, Long voiceUserId) {
		bladeStringRedis.del(start_msg + userId + ":" + voiceUserId);
	}

	/**
	 * 获取消息
	 *
	 * @param userId 用户Id
	 */
	public String getOfflineStartMsg(Long userId, Long voiceUserId) {
		return bladeStringRedis.get(start_msg + userId + ":" + voiceUserId);
	}


	/**
	 * 获取最后一条消息
	 *
	 * @param userId      登录的用户Id
	 * @param voiceUserId 主播Id
	 * @return 消息
	 */
	public String getNewMsg(long userId, long voiceUserId) {
		return bladeStringRedis.hGet(new_msg + userId, String.valueOf(voiceUserId));
	}

	/**
	 * 更新最后一条消息
	 *
	 * @param userId      登录用户/接受用户
	 * @param voiceUserId 主播Id
	 */
	public void updateNewMsg(long userId, long voiceUserId, String lastMsg) {
		bladeStringRedis.hSet(new_msg + userId, String.valueOf(voiceUserId), lastMsg);
	}

	/**
	 * 删除最后一条消息
	 *
	 * @param voiceUserId 主播Id
	 */
	public void deleteNewMsg(long userId, long voiceUserId) {
		bladeStringRedis.hDel(new_msg + userId, String.valueOf(voiceUserId));
	}

	/**
	 * 获取用户会话列表
	 *
	 * @param userId 登录的用户Id
	 * @return 消息
	 */
	public List<String> getNewMsgList(long userId) {
		return new ArrayList<>(bladeStringRedis.keys(new_msg + userId));
	}

	public Map<Long, String> getNewMsgList(long userId, List<Long> voiceUserIdList) {
		Map<Long, String> map = new HashMap<>();
		List<String> sessionDialogs = new ArrayList<>();
		for (Long fromId : voiceUserIdList) {
			sessionDialogs.add(String.valueOf(fromId));
		}
		List<String> list = bladeStringRedis.hmGet(new_msg + userId, sessionDialogs);
		for (int i = 0; i < voiceUserIdList.size(); i++) {
			Long fromId = voiceUserIdList.get(i);
			String str = list.get(i);
			if (str == null) {
				str = "";
			}
			map.put(fromId, str);
		}
		return map;
	}

	public void incrementSessionCount(long userId, String voiceUserId) {
		bladeStringRedis.hIncrBy(session_count + userId, voiceUserId, 1);
	}

	// 角标-1
	public void decrementSessionCount(long userId, long voiceUserId) {
		bladeStringRedis.hIncrBy(session_count + userId, String.valueOf(voiceUserId), -1);
	}

	// 清除会话角标
	public void deleteSessionCount(long userId, long voiceUserId) {
		bladeStringRedis.hDel(session_count + userId, userId + "-" + voiceUserId, voiceUserId + "-" + userId);
	}

	// 获取所有角标
	public int getSessionCount(long userId) {
		List<String> values = new ArrayList<>(bladeStringRedis.hVals(session_count + userId));
		int totalCount = 0;
		for (String str : values) {
			int count = Integer.parseInt(str);
			totalCount += count;
		}
		return totalCount;
	}

	/**
	 * 批量获取角标
	 *
	 * @param userId          用户Id
	 * @param voiceUserIdList 主播列表
	 */
	public Map<Long, Integer> getSessionCount(long userId, List<Long> voiceUserIdList) {
		List<String> collection = new ArrayList<>();
		for (Long voiceUserId : voiceUserIdList) {
			collection.add(voiceUserId + "-" + userId);
			collection.add(userId + "-" + voiceUserId);
		}
		Map<Long, Integer> map = new HashMap<>();
		List<String> list = bladeStringRedis.hmGet(session_count + userId, collection);
		for (int i = 0; i < voiceUserIdList.size(); i++) {
			int destIndex = i * 2;
			int fromIndex = destIndex + 1;
			String destValue = list.get(destIndex);
			String fromValue = list.get(fromIndex);
			int count = 0;
			if (StringUtils.isNotBlank(destValue)) {
				count = count + Integer.parseInt(destValue);
			}
			if (StringUtils.isNotBlank(fromValue)) {
				count = count + Integer.parseInt(fromValue);
			}
			map.put(voiceUserIdList.get(i), count);
		}
		return map;
	}

	/**
	 * 获取免费时间
	 *
	 * @return 秒数
	 */
	public int getVoiceFreeSeconds() {
		String freeSeconds = bladeStringRedis.get(free_seconds);
		if (StringUtils.isBlank(freeSeconds)) {
			freeSeconds = "0";
			bladeStringRedis.set(free_seconds, freeSeconds);
		}
		return Integer.parseInt(freeSeconds);
	}

	/**
	 * 免费时间弹框
	 *
	 * @return 是否记录
	 */
	public boolean hasPopRecord(long userId) {
		String str = bladeStringRedis.hGet(free_pop, String.valueOf(userId));
		if (StringUtils.isBlank(str)) {
			return false;
		}
		int pop = Integer.parseInt(str);
		return pop == 1;
	}

	/**
	 * 更新弹框
	 *
	 * @param userId 用户Id
	 */
	public void updatePopRecord(Long userId) {
		bladeStringRedis.hSet(free_pop, String.valueOf(userId), String.valueOf(1));
	}
}
