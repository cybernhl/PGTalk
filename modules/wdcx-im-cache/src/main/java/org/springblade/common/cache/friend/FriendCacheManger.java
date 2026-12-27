package org.springblade.common.cache.friend;

import com.google.common.collect.Lists;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Tyd
 * @date 2020/12/08 9:33
 */
@Component
public class FriendCacheManger {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	@Autowired
	private FriendManager friendManager;

	public static final String USER_FRIENDS = "UserFriends:";

    public void setFriends(long userId, long destId) {
        if (userId > 0 && destId > 0) {
            bladeStringRedis.sAdd(USER_FRIENDS + userId, String.valueOf(destId));
            bladeStringRedis.sAdd(USER_FRIENDS + destId, String.valueOf(userId));
        }
    }

    public void addFriends(long userId, long friendId) {
        if (userId > 0 && friendId > 0) {
            String key = USER_FRIENDS + userId;
            bladeStringRedis.sAdd(key, String.valueOf(friendId));
        }
    }

    public void deleteFriend(long userId, long destId) {
        if (userId > 0 && destId > 0) {
            String key = USER_FRIENDS + userId;
			bladeStringRedis.sRem(key, String.valueOf(destId));
            key = USER_FRIENDS + destId;
			bladeStringRedis.sRem(key, String.valueOf(userId));
        }

    }

    public Set<String> getMixFriend(long userId, long friendId, long replyUserId) {
        String userKey = USER_FRIENDS + userId;
        String friendKey = USER_FRIENDS + friendId;
        String replyKey = USER_FRIENDS + replyUserId;
        if (replyUserId > 0) {
			List<String> list = Lists.newArrayList();
			list.add(friendKey);
			list.add(replyKey);
			return bladeStringRedis.sInter(userKey, list);
        } else {
            return bladeStringRedis.sInter(userKey, friendKey);
        }
    }

    /**
     * 刷新好友缓存
     *
     * @param userId   好友Id
     * @param nickName 修改的好友昵称
     */
    public void refreshFriendCacheNickName(Long userId, String nickName) {
        String userKey = USER_FRIENDS + userId;
        Set<String> members = bladeStringRedis.sMembers(userKey);
        for (String member : members) {
            long friendId = Long.parseLong(member);
			friendManager.updateFriendNickName(friendId, userId, nickName);
        }
    }

	/**
	 * 好友列表（包含黑名单）
	 *
	 * @param userId 登录用户
	 * @return 好友
	 */
	public Set<Long> getFriendList(Long userId) {
		Set<String> tempSet = bladeStringRedis.sMembers(USER_FRIENDS + userId);
		return tempSet.stream().map(item -> Long.parseLong(item)).collect(Collectors.toSet());
	}

	public void deleteFriend(long userId) {
		bladeStringRedis.expire(RedisConstant.USER_FRIENDS + userId, Duration.ofMinutes(1));
	}
}
