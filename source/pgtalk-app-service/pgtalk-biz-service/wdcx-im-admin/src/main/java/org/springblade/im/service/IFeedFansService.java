package org.springblade.im.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.feed.entity.FeedFans;

/**
 * life追蹤
 *
 */
public interface IFeedFansService extends IService<FeedFans> {

	/**
	 * 補好友訂閲
	 * @param feedUserId
	 * @param fansUserId
	 */
	void subscribe(Long feedUserId, Long fansUserId);
}
