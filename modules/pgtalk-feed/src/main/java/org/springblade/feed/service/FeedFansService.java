package org.springblade.feed.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.feed.entity.FeedFans;
import org.springblade.im.feed.vo.FeedSubscribe;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-09
 */
public interface FeedFansService extends IService<FeedFans> {

    /**
     * @param feedUserId 关注的用户ID
     * @param fansUserId 粉丝ID
     * @return 是否关注成功
     */
	Boolean subscribe(Long feedUserId, Long fansUserId, Integer subscribe);

	/**
     * @param feedUserId 取消关注的用户ID
     * @param fansUserId 粉丝ID
     * @return 是否取消关注成功
     */
    boolean unSubscribe(Long feedUserId, Long fansUserId);

    /**
     * @param feedUserId 关注的用户ID
     * @return 粉丝列表
     */
    List<FeedFans> getFeedFansList(Long feedUserId);

    /**
     * 获取粉丝id列表
     * @param feedUserId Life用户Id
     * @return 粉丝id列表
     */
    Set<Long> getFeedFansUserIdList(Long feedUserId);

    /**
     * @param feedUserId 取消关注的用户ID
     * @param fansUserId 粉丝ID
     * @return 是否关注
     */
    boolean isSubscribe(Long feedUserId, Long fansUserId);

    /**
     *
     * @param fansUserId 粉丝ID
     * @return 追踪朋友圈用户Id
     */
    Set<Long> getSubscribeUserIdList(Long fansUserId);

    /**
     * @param pageDTO 分页参数
     * @param fansUserId 粉丝ID
     * @return 追踪朋友圈用户信息
     */
    List<FeedSubscribe> getFeedSubscribeList(PageDTO pageDTO, Long fansUserId);

    boolean subscribeUsers(String ids,long userId);

    Integer statisticsFansNum(Long userId);

    Integer statisticsFollowNum(Long userId);

	List<FeedSubscribe> getFriendFeedSubscribeList(PageDTO pageDTO, Long userId, Long destId);

	/**
	 * 追蹤后是否開啓推播通知
	 * @return
	 */
	FeedFans enablePush(Long feedUserId, Long fansUserId,Integer isEnablePush);

	FeedFans getFeedFans(Long feedUserId, Long fansUserId);

	List<Long> getFeedFans(Long feedUserId);

	boolean unSubscribeByDelFriend(Long feedUserId, Long fansUserId);
}
