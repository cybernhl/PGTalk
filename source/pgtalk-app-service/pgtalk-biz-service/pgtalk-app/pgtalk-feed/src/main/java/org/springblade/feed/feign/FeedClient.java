package org.springblade.feed.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.feed.cache.FeedCacheManager;
import org.springblade.feed.service.FeedFansService;
import org.springblade.feed.service.FeedService;
import org.springblade.im.feed.dto.FeedAddDTO;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.mongo.model.document.FeedDoc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 朋友圈
 *
 * @author Tyd
 * @date 2021/06/10 10:27
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class FeedClient implements IFeedClient {

	@Autowired
	private FeedService feedService;
	@Autowired
	private FeedCacheManager feedCacheManager;
	@Autowired
	private FeedFansService feedFansService;

	@Override
	public void addFeed(FeedAddDTO feedAddDTO) {
		feedService.addFeed(feedAddDTO);
	}

	@Override
	public void deleteFeedByExt(String ext) {
		FeedDoc feedByExt = feedService.getFeedByExt(ext);
		if (feedByExt != null) {
			feedService.deleteFeed(feedByExt.getFeedId(), feedByExt.getUserId());
		}
	}

	@Override
	public void updateFeed(long userId, String userName, String headUrl) {
		feedService.updateFeed(userId, userName, headUrl);
	}

	@Override
	public void deleteFriendFeed(long userId, long destId) {
		feedService.deleteFriendFeed(userId, destId);
	}

	@Override
	public void deleteUserFeed(long userId) {
		feedService.deleteUserFeed(userId);
	}

	@Override
	public R<Boolean> subscribe(Long feedUserId, Long fansUserId) {
		feedFansService.subscribe(feedUserId, fansUserId, 1);
		feedFansService.subscribe(fansUserId, feedUserId, 1);
		return R.status(true);
	}

	@Override
	public R<Boolean> unSubscribe(Long feedUserId, Long fansUserId) {
		return R.status(feedFansService.unSubscribeByDelFriend(feedUserId, fansUserId));
	}
}
