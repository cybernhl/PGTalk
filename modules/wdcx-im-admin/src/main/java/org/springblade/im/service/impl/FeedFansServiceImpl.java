package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.feed.entity.FeedFans;
import org.springblade.im.mapper.FeedFansMapper;
import org.springblade.im.service.IFeedFansService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * life追蹤
 */
@Service
public class FeedFansServiceImpl extends ServiceImpl<FeedFansMapper, FeedFans> implements IFeedFansService {

	@Override
	@RedisLock(value = "FeedFansSubscribeLock:", param = "#fansUserId")
	public void subscribe(Long feedUserId, Long fansUserId) {
		FeedFans feedFans = new FeedFans();
		feedFans.setFeedUserId(feedUserId);
		feedFans.setFansUserId(fansUserId);
		feedFans.setIsSubscribe(1);
		feedFans.setSubscribeTime(LocalDateTime.now());
		save(feedFans);
	}
}
