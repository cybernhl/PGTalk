package org.springblade.common.cache.friend;


import com.alibaba.fastjson.JSON;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.model.FriendInfo;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.utils.Func;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;

/**
 * @author Tyd
 * @date 2020/08/10 10:01
 */
@Component
public class FriendManager {

	@Autowired
	private BladeStringRedis bladeRedis;

	public void updateFriendBlack(long userId, long friendId, boolean isBlack) {
		FriendInfo friendInfo = getFriend(userId, friendId);
		if (friendInfo == null) {
			friendInfo = new FriendInfo();
		}
		friendInfo.setIsBlack(isBlack ? 1 : 0);
		bladeRedis.hSet(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId), Func.toJson(friendInfo));
	}

	public void updateFriendReceive(long userId, long friendId, int receive) {
		FriendInfo friendInfo = getFriend(userId, friendId);
		if (friendInfo == null) {
			friendInfo = new FriendInfo();
		}
		friendInfo.setReceiveTip(receive);
		bladeRedis.hSet(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId), Func.toJson(friendInfo));
	}

	public void updateFriendRemark(long userId, long friendId, String remark) {
		FriendInfo friendInfo = getFriend(userId, friendId);
		if (friendInfo == null) {
			friendInfo = new FriendInfo();
		}
		friendInfo.setRemark(remark);
		bladeRedis.hSet(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId), Func.toJson(friendInfo));
	}

	public void updateFriendNickName(long userId, long friendId, String nickName) {
		FriendInfo friendInfo = getFriend(userId, friendId);
		if (friendInfo == null) {
			friendInfo = new FriendInfo();
		}
		friendInfo.setNickName(nickName);
		bladeRedis.hSet(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId), Func.toJson(friendInfo));
	}

	public void updateFriend(long userId, long friendId, FriendInfo friendInfo) {
		bladeRedis.hSet(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId), Func.toJson(friendInfo));
	}

	public void removeFriend(long userId, long friendId) {
		bladeRedis.hDel(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId));
	}

	/**
	 * @param userId   用户id
	 * @param friendId 好友id
	 * @return 好友设置
	 */
	public FriendInfo getFriend(long userId, long friendId) {
		String friend = bladeRedis.hGet(RedisConstant.FRIENDS_RELATION + userId, String.valueOf(friendId));
		if (Func.isNotBlank(friend)) {
			return JSON.parseObject(friend,FriendInfo.class);
		}
		return null;
	}

	public Map<String, String> getAllFriend(long userId) {
		return bladeRedis.hGetAll(RedisConstant.FRIENDS_RELATION + userId);
	}

	public void removeUserFriend(long userId) {
		bladeRedis.expire(RedisConstant.FRIENDS_RELATION + userId, Duration.ofMinutes(1));
	}
}
