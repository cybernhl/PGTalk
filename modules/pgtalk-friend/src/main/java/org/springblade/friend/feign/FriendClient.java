package org.springblade.friend.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.friend.service.FriendGroupService;
import org.springblade.friend.service.FriendRecommendActivityService;
import org.springblade.friend.service.FriendService;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.feign.IFriendClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 好友
 * @author Tyd
 * @date 2021/06/08 10:37
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class FriendClient implements IFriendClient {

	@Autowired
	private FriendService friendService;
	@Autowired
	private FriendGroupService friendGroupService;
	@Autowired
	private FriendRecommendActivityService friendRecommendActivityService;

	@Override
	public R<Set<Long>> getUserBlackList(Long userId, Boolean isShow) {
		return R.data(friendService.getUserBlackList(userId, isShow));
	}

	@Override
	public R<Set<String>> getMixFriend(long userId, long friendId, long replyUserId) {
		return R.data(friendService.getMixFriend(userId, friendId, replyUserId));
	}

	@Override
	public R<List<Friend>> getFriends(Long userId) {
		return R.data(friendService.getFriends(userId));
	}

	@Override
	public R<Boolean> isFriend(Long userId, Long destId) {
		return R.data(friendService.isFriend(userId, destId));
	}

	@Override
	public R<Boolean> updateFriendUserFeedPrivate(int priv, long userId, long friendId) {
		return R.data(friendService.updateFriendUfeedPriv(priv, userId, friendId));
	}

	@Override
	public R<Boolean> updateFriendFeedPrivate(int priv, long userId, long friendId) {
		return R.data(friendService.updateFriendfeedPriv(priv, userId, friendId));
	}

	@Override
	public R<Map<String, Object>> getFeedAuth(long userId, long friendId) {
		return R.data(friendService.getFeedAuth(userId, friendId));
	}

	@Override
	public R<List<Long>> getFriendIdList(long userId) {
		return R.data(friendService.getFriendIdList(userId));
	}

	@Override
	public R<Boolean> checkRecommendActivity(long userId, long createTime) {
		return R.data(friendRecommendActivityService.checkRecommendActivity(userId,createTime));
	}

	@Override
	public List<Map<String, Object>> getFriendList(long userId) {
		return friendService.getFriendList(userId);
	}

	@Override
	public Map<String, Object> getUserFriends(Long userId) {
		return friendGroupService.getUserFriends(userId);
	}

	@Override
	public void delUserIdFriend(long userId) {
		friendService.logoutAccountByDeleteFriend(userId);
	}

	@Override
	public R<Integer> statisticsFriendNum(Long userId) {
		return R.data(friendService.statisticsFriendNum(userId));
	}

	@Override
	public R<Friend> getFriendFromDatabase(long userId, long destId, Integer isFriend) {
		return R.data(friendService.getFriendFromDatabase(userId, destId, isFriend));
	}
}
