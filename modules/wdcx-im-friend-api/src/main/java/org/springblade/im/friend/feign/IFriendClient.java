package org.springblade.im.friend.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.friend.entity.Friend;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FRIEND_NAME
)
public interface IFriendClient {

	String API_PREFIX = "/client";
	String GET_USER_BLACK_LIST = API_PREFIX + "/get-user-black-list";
	String GET_MIX_FRIEND = API_PREFIX + "/get-mix-friend";
	String GET_FRIENDS = API_PREFIX + "/get-friends";
	String IS_FRIEND = API_PREFIX + "/is-friend";
	String UPDATE_FRIEND_USER_FEED_PRIVATE = API_PREFIX + "/update-friend-user-feed-private";
	String UPDATE_FRIEND_FEED_PRIVATE = API_PREFIX + "/update-friend-feed-private";
	String GET_FEED_AUTH = API_PREFIX + "/get-feed-auth";
	String GET_FRIEND_ID_LIST = API_PREFIX + "/get-friend-id-list";
	String GET_FRIEND_LIST = API_PREFIX + "/get-friend-list";
	String GET_USER_FRIENDS = API_PREFIX + "/get-user-friends";
	String CHECK_RECOMMEND_ACTIVITY = API_PREFIX + "/check-recommend-activity";
	String DEL_USERID_FRIEND = API_PREFIX + "/del-userid-friend";
	String STATISTICS_FRIEND_NUM = API_PREFIX + "/statistics-friend-num";
	String GET_FRIEND_FROM_DATABASE = API_PREFIX + "/get-friend-from-database";

	/**
	 * 获取我拉黑的好友和拉黑我的好友ids
	 * 和我不可以看 还有我 不看的好友ids
	 *
	 * @param userId
	 * @return
	 */
	@PostMapping(GET_USER_BLACK_LIST)
	R<Set<Long>> getUserBlackList(@RequestParam Long userId, @RequestParam Boolean isShow);

	/**
	 * 好友交集
	 *
	 * @param userId
	 * @param friendId
	 * @param replyUserId
	 * @return
	 */
	@PostMapping(GET_MIX_FRIEND)
	R<Set<String>> getMixFriend(@RequestParam long userId, @RequestParam long friendId, @RequestParam long replyUserId);


	/**
	 * 获取好友
	 *
	 * @param userId
	 * @return
	 */
	@PostMapping(GET_FRIENDS)
	R<List<Friend>> getFriends(@RequestParam Long userId);

	/**
	 * 是否好友
	 *
	 * @param userId
	 * @param destId
	 * @return
	 */
	@PostMapping(IS_FRIEND)
	R<Boolean> isFriend(@RequestParam Long userId, @RequestParam Long destId);

	/**
	 * 设置我的朋友圈对好友权限
	 *
	 * @param priv
	 * @param userId
	 * @param friendId
	 * @return
	 */
	@PostMapping(UPDATE_FRIEND_USER_FEED_PRIVATE)
	R<Boolean> updateFriendUserFeedPrivate(@RequestParam int priv, @RequestParam long userId, @RequestParam long friendId);

	/**
	 * 设置好友的朋友圈
	 *
	 * @param priv
	 * @param userId
	 * @param friendId
	 * @return
	 */
	@PostMapping(UPDATE_FRIEND_FEED_PRIVATE)
	R<Boolean> updateFriendFeedPrivate(@RequestParam int priv, @RequestParam long userId, @RequestParam long friendId);

	/**
	 * 获取朋友圈权限
	 *
	 * @param userId
	 * @param friendId
	 * @return
	 */
	@PostMapping(GET_FEED_AUTH)
	R<Map<String, Object>> getFeedAuth(@RequestParam long userId, @RequestParam long friendId);

	@PostMapping(GET_FRIEND_ID_LIST)
	R<List<Long>> getFriendIdList(@RequestParam long userId);

	@PostMapping(CHECK_RECOMMEND_ACTIVITY)
	R<Boolean> checkRecommendActivity(@RequestParam long userId, @RequestParam long createTime);

	@GetMapping(GET_FRIEND_LIST)
	List<Map<String, Object>> getFriendList(@RequestParam long userId);

	@GetMapping(GET_USER_FRIENDS)
	Map<String, Object> getUserFriends(@RequestParam Long userId);

	@PostMapping(DEL_USERID_FRIEND)
	void delUserIdFriend(@RequestParam long userId);

	@PostMapping(STATISTICS_FRIEND_NUM)
	R<Integer> statisticsFriendNum(@RequestParam Long userId);

	@PostMapping(GET_FRIEND_FROM_DATABASE)
	R<Friend> getFriendFromDatabase(@RequestParam long userId,@RequestParam long destId,@RequestParam Integer isFriend);
}
