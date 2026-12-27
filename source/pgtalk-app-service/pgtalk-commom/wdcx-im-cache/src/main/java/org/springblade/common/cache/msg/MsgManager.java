package org.springblade.common.cache.msg;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.DeviceType;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author Tyd
 * @date 2020/07/28 15:05
 */
@Slf4j
@Component
public class MsgManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	private String getConfirmPrefix(long userId, DeviceType deviceType) {
		return RedisConstant.MSG_CONFIRM + userId + ":" + deviceType.getValue();
	}

	/**
	 * 添加一条待确认消息
	 *
	 * @param userId
	 * @param msg
	 */
	public void addConfirmMsg(long userId, String msgId, String msg, DeviceType deviceType) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hSet(getConfirmPrefix(userId, deviceType), msgId, msg);
	}

	/**
	 * 删除一条待确认消息
	 *
	 * @param userId
	 * @param msgId
	 */
	public void removeConfirmMsg(long userId, String msgId, DeviceType deviceType) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hDel(getConfirmPrefix(userId, deviceType), msgId);
	}

	public void deleteConfirmMsg(long userId) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.del(RedisConstant.MSG_CONFIRM);
	}

	/**
	 * 待确认列表
	 *
	 * @param userId
	 * @return
	 */
	public Map<String, String> getConfirmMsgList(long userId, DeviceType deviceType) {
		return bladeStringRedis.hGetAll(getConfirmPrefix(userId, deviceType));
	}

	/**
	 * 根据id查询消息
	 *
	 * @param userId
	 * @param msgId
	 * @return
	 */
	public String getConfirmMsg(long userId, String msgId, DeviceType deviceType) {
		return bladeStringRedis.hGet(RedisConstant.MSG_CONFIRM + userId + ":" + deviceType.getValue(), msgId);
	}

	public void updateSessionCount(long userId, String sessionObj, long sessionCount) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hSet(RedisConstant.SESSIONS_ + userId, sessionObj, sessionCount + "");
	}

	public void incrBySessionCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hIncrBy(RedisConstant.SESSIONS_ + userId, sessionObj, 1);
	}

	public void decrBySessionCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		long newValue = bladeStringRedis.hIncrBy(RedisConstant.SESSIONS_ + userId, sessionObj, -1);
		if (newValue < 0) {
			updateSessionCount(userId, sessionObj);
		}
	}

	public long getSessionCount(long userId, String sessionObj) {
		String cacheCount = bladeStringRedis.hGet(RedisConstant.SESSIONS_ + userId, sessionObj);
		return StringUtils.isBlank(cacheCount) ? 0 : Long.parseLong(cacheCount);
	}

	public void removeSessionCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hDel(RedisConstant.SESSIONS_ + userId, sessionObj);
	}

	public void updateSessionCount(long userId, String sessionObj) {
		bladeStringRedis.hSet(RedisConstant.SESSIONS_ + userId, sessionObj, "0");
	}

	public Map<String, String> getSessionCountList(long userId) {
		return bladeStringRedis.hGetAll(RedisConstant.SESSIONS_ + userId);
	}

	public String getNewMsg(String sessionDialog) {
		return bladeStringRedis.hGet(RedisConstant.NEW_MSG, sessionDialog);
	}

	public void updateNewMsg(String sessionDialog, String lastMsg) {
		bladeStringRedis.hSet(RedisConstant.NEW_MSG, sessionDialog, lastMsg);
	}

	public void deleteNewMsg(String sessionDialog) {
		bladeStringRedis.hDel(RedisConstant.NEW_MSG, sessionDialog);
	}

	public void removeNewMsg(long userId, String key) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hDel(RedisConstant.NEW_MSG, RedisConstant.getSessionsMsgKey(userId, key));
	}

	public List<String> getOfflineNoticeList(long userId) {
		return bladeStringRedis.lRange(RedisConstant.OFFLINE_NOTICE + userId, 0, -1);
	}

	public List<String> getAnnouncement(long userId) {
		return bladeStringRedis.lRange(RedisConstant.ANNOUNCEMENT + userId, 0, -1);
	}

	public List<String> getActivity(long userId) {
		return bladeStringRedis.lRange(RedisConstant.ACTIVITY + userId, 0, -1);
	}

	public void removeOfflineNotice(long fromId, String msgId) {
		bladeStringRedis.rPop(RedisConstant.OFFLINE_NOTICE + fromId);
		bladeStringRedis.hDel(RedisConstant.OFFLINE_NOTICE_MSG + fromId, msgId);
	}

	public void addOfflineNoticeMsg(long userId, String msgId, String msg) {
		bladeStringRedis.hSet(RedisConstant.OFFLINE_NOTICE_MSG + userId, msgId, msg);
		bladeStringRedis.lPush(RedisConstant.OFFLINE_NOTICE + userId, msg);
	}

	public String getOfflineNoticeMsg(long userId, String msgId) {
		return bladeStringRedis.hGet(RedisConstant.OFFLINE_NOTICE_MSG + userId, msgId);
	}

	/**
	 * 消息去重
	 *
	 * @author Tyd
	 * @date 2020/6/23 17:23
	 */
	public boolean messageDeduplication(long userId, String msgId, int msgType, String msg) {
		try {
			String msgKey = userId + "_" + msgId + "_" + msgType;
			boolean exist = bladeStringRedis.getValueOps().setIfPresent(msgKey, msg, 1L, TimeUnit.SECONDS);
			if (exist) {
				return true;
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return false;
	}

	/**
	 * 检测需要好友验证的消息格式
	 *
	 * @param messageType
	 * @return 需要 返回 true 不需要返回 false
	 */
	public boolean p2pMessageType(int messageType) {
		Integer[] types = {
			IMConstants.MSG_TYPE_IMG,
			IMConstants.MSG_TYPE_FILE,
			IMConstants.MSG_TYPE_VOICE,
			IMConstants.MSG_TYPE_RED_PACKET,
			IMConstants.MSG_TYPE_TRANSFER,
			IMConstants.MSG_TYPE_SEND_CARD,
			IMConstants.MSG_TYPE_SEND_LOCATION,
			IMConstants.MSG_TYPE_SEND_VIDEO,
			IMConstants.MSG_TYPE_HEARTBEAT,
			IMConstants.MSG_TYPE_EMOJI_YUN,
			IMConstants.MSG_TYPE_AA_RECEIVE,
			IMConstants.MESSAGE_PUBLIC_ARTICLE,
			IMConstants.TO_MESSAGE_TYPE_VOICE_REQUEST,
			IMConstants.TO_MESSAGE_TYPE_VIDEO_REQUEST,
			IMConstants.AUDIO_VIDEO_START,
			IMConstants.AUDIO_VIDEO_164,
		};
		Set<Integer> set = new HashSet<>(Arrays.asList(types));
		return set.contains(messageType);
	}

	/**
	 * 清空离线会话消息
	 *
	 * @param userId
	 * @param destType 1 个人 2 群组
	 */
	public void cleanSession(long userId, long destId, int destType) {
		try {
			if (destType == IMConstants.MSG_FROM_P2P) {
				String sessionTemp = RedisConstant.SESSIONS_ + userId;
				String onlineSessionTemp = RedisConstant.ONLINE_SESSIONS + userId;
				String sessionObj = destId + "-" + IMConstants.MSG_FROM_P2P;
				String sessionDialog = RedisConstant.SESSIONS_MSG_ + userId + "-" + sessionObj;
				bladeStringRedis.hDel(RedisConstant.NEW_MSG, sessionDialog);
				bladeStringRedis.hDel(sessionTemp, sessionObj);
				bladeStringRedis.hDel(onlineSessionTemp, sessionObj);
			} else if (destType == IMConstants.MSG_FROM_GROUP) {
				String sessionTemp = RedisConstant.SESSIONS_ + userId;
				String onlineSessionTemp = RedisConstant.ONLINE_SESSIONS + userId;
				String sessionObj = destId + "-" + IMConstants.MSG_FROM_GROUP;
				String sessionDialog = RedisConstant.SESSIONS_MSG_ + userId + "-" + sessionObj;
				bladeStringRedis.hDel(RedisConstant.NEW_MSG, sessionDialog);
				bladeStringRedis.hDel(sessionTemp, sessionObj);
				bladeStringRedis.hDel(onlineSessionTemp, sessionObj);
			}
		} catch (Exception e) {
			log.error("清空离线会话消息異常：{}",e.getMessage(), e);
		}
	}

	public void cleanUserSessions(long userId) {
		bladeStringRedis.del(RedisConstant.SESSIONS_ + userId, RedisConstant.ONLINE_SESSIONS + userId);
	}


	public void accountDeletionClearSession(Long userId, List<Long> ids, int destType) {
		// 用戶個人的會話
		List<String> userSessions = ids.stream().map(item -> {
			String sessionObj = item + "-" + destType;
			return RedisConstant.SESSIONS_MSG_ + userId + "-" + sessionObj;
		}).collect(Collectors.toList());
		if (destType == IMConstants.MSG_FROM_P2P) {
			// 好友針對用戶的會話
			List<String> friendSessions = ids.stream().map(item -> {
				String sessionObj = userId + "-" + destType;
				return RedisConstant.SESSIONS_MSG_ + item + "-" + sessionObj;
			}).collect(Collectors.toList());
			userSessions.addAll(friendSessions);
		}
		if (userSessions.size() > 0) {
			bladeStringRedis.hDel(RedisConstant.NEW_MSG, userSessions.toArray(new String[userSessions.size()]));
		}
	}

	public Map<String, String> getSyncCountList(long userId) {
		return bladeStringRedis.hGetAll(RedisConstant.SYNC_ + userId);
	}

	public void incrSyncCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hIncrBy(RedisConstant.SYNC_ + userId, sessionObj, 1);
	}

	public void decrSyncCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		long newValue = bladeStringRedis.hIncrBy(RedisConstant.SYNC_ + userId, sessionObj, -1);
		if (newValue <= 0) {
			removeSyncCount(userId, sessionObj);
		}
	}

	public void removeSyncCount(long userId, String sessionObj) {
		bladeStringRedis.hDel(RedisConstant.SYNC_ + userId, sessionObj);
	}

	public Set<String> getOfflineReadSessionList(Long userId, Integer count) {
		String pattern = RedisConstant.READ_MSG_OFFLINE + userId + ":*";
		return getScanKeySet(pattern, count);
	}

	public Set<String> getScanKeySet(String pattern, Integer count) {
		Set<String> result = new HashSet<>();
		ScanOptions options = ScanOptions.scanOptions().count(count).match(pattern).build();
		StringRedisTemplate redisTemplate = bladeStringRedis.getRedisTemplate();
		RedisSerializer<String> redisSerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
		try (Cursor<String> cursor = redisTemplate.executeWithStickyConnection(redisConnection -> new ConvertingCursor<>(redisConnection.scan(options), redisSerializer::deserialize))) {
			while (cursor != null && cursor.hasNext()) {
				result.add(cursor.next());
			}
		} catch (IOException e) {
			log.error("Redis Scan執行異常：{}", e.getMessage(), e);
			return new HashSet<>();
		}
		return result;
	}

	public List<String> getOfflineReadMsgList(String key) {
		return bladeStringRedis.lRange(key,0,-1);
	}

	public List<String> getOfflineReadMsgList(Long userId, Long destId) {
		return bladeStringRedis.lRange(RedisConstant.READ_MSG_OFFLINE + userId + ":" + destId,0,-1);
	}

	public void removeOfflineReadMsg(long userId, long destId) {
		bladeStringRedis.del(RedisConstant.READ_MSG_OFFLINE + userId + ":" + destId);
		bladeStringRedis.sRem(RedisConstant.READ_MSG_OFFLINE_USER + userId, destId + "");
	}

	public void addOfflineReadMsg(long userId, long destId, List<String> list) {
		bladeStringRedis.lPush(RedisConstant.READ_MSG_OFFLINE + userId + ":" + destId, list.toArray(new String[0]));
		bladeStringRedis.expire(RedisConstant.READ_MSG_OFFLINE + userId + ":" + destId, Duration.ofDays(30));

		bladeStringRedis.sAdd(RedisConstant.READ_MSG_OFFLINE_USER + userId, destId + "");
		bladeStringRedis.expire(RedisConstant.READ_MSG_OFFLINE_USER + userId, Duration.ofDays(30));
	}

	public Set<String> getOfflineReadSessionList(Long userId) {
		return bladeStringRedis.sMembers(RedisConstant.READ_MSG_OFFLINE_USER + userId);
	}

	public Long getOfflineReBackMsgListLength(long userId) {
		return bladeStringRedis.lLen(RedisConstant.RE_BACK_MSG_OFFLINE + userId);
	}

	public String removeOfflineReBackMsg(long userId) {
		return bladeStringRedis.rPop(RedisConstant.RE_BACK_MSG_OFFLINE + userId);
	}

	public void addOfflineReBackMsg(long userId, String msg) {
		bladeStringRedis.lPush(RedisConstant.RE_BACK_MSG_OFFLINE + userId, msg);
	}

	public Map<String, String> getGroupAtUserMap(Long userId) {
		return bladeStringRedis.hGetAll(RedisConstant.getAtUserKey(userId));
	}

	public void addGroupAtUser(Long userId, Long groupId, String msgId) {
		bladeStringRedis.hSet(RedisConstant.getAtUserKey(userId), groupId.toString(), msgId);
	}

	public void delGroupAtUser(Long userId, Long groupId) {
		bladeStringRedis.hDel(RedisConstant.getAtUserKey(userId), groupId.toString());
	}

	public Map<String, String> getOnlineCountList(long userId) {
		return bladeStringRedis.hGetAll(RedisConstant.ONLINE_SESSIONS + userId);
	}

	public void incrOnlineCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		bladeStringRedis.hIncrBy(RedisConstant.ONLINE_SESSIONS + userId, sessionObj, 1);
	}

	public void decrOnlineCount(long userId, String sessionObj) {
		if (userId <= 0) {
			return;
		}
		int result = Func.toInt(bladeStringRedis.hGet(RedisConstant.ONLINE_SESSIONS + userId, sessionObj), 0);
		if (result <= 0) {
			return;
		}
		bladeStringRedis.hIncrBy(RedisConstant.ONLINE_SESSIONS + userId, sessionObj, -1);
	}

	public void removeOnlineCount(long userId, String sessionObj) {
		bladeStringRedis.hDel(RedisConstant.ONLINE_SESSIONS + userId, sessionObj);
	}

	public void updateOnlineCount(long userId, String sessionObj) {
		bladeStringRedis.hSet(RedisConstant.ONLINE_SESSIONS + userId, sessionObj, "0");
	}
}
