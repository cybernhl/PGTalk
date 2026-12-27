package org.springblade.im.feed.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.feed.dto.FeedAddDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 朋友圈
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FEED_NAME
)
public interface IFeedClient {

	String API_PREFIX = "/client";
	String ADD_FEED = API_PREFIX + "/addFeed";
	String UPDATE_FEED = API_PREFIX + "/update-feed";
	String DELETE_FRIEND_FEED = API_PREFIX + "/delete-friend-feed";
	String DELETE_FEED = API_PREFIX + "/delete-feed";
	String DELETE_USER_FEED = API_PREFIX + "/delete-user-feed";
	String GET_LIFE_SCORE = API_PREFIX + "/get-life-score";
	String GET_ALL_INDEX_LIFE_Scores = API_PREFIX + "/get-all-index-life-scores";
	String SUBSCRIBE = API_PREFIX + "/subscribe";
	String UNSUBSCRIBE = API_PREFIX + "/unSubscribe";

	@PostMapping(UPDATE_FEED)
	void updateFeed(@RequestParam long userId, @RequestParam String userName, @RequestParam String headUrl);

	@PostMapping(DELETE_FRIEND_FEED)
	void deleteFriendFeed(@RequestParam long userId, @RequestParam long destId);

	/**
	 * 朋友圈
	 */
	@PostMapping(value = ADD_FEED)
	void addFeed(@RequestBody FeedAddDTO feedAddDTO);

	@PostMapping(value = DELETE_FEED)
	void deleteFeedByExt(@RequestParam String ext);

	@PostMapping(value = DELETE_USER_FEED)
	void deleteUserFeed(@RequestParam long userId);

	@PostMapping(value = SUBSCRIBE)
	R<Boolean> subscribe(@RequestParam Long feedUserId,@RequestParam Long fansUserId);

	@PostMapping(value = UNSUBSCRIBE)
	R<Boolean> unSubscribe(@RequestParam Long feedUserId,@RequestParam Long fansUserId);
}
