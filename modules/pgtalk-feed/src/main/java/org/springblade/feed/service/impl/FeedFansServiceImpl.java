package org.springblade.feed.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.friend.FriendCacheManger;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.feed.sender.FanoutSender;
import org.springblade.feed.service.FeedFansService;
import org.springblade.im.feed.entity.FeedFans;
import org.springblade.im.feed.vo.FeedSubscribe;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.live.vo.VoiceChatSubscribe;
import org.springblade.im.mapper.FeedFansMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-09
 */
@Service
public class FeedFansServiceImpl extends ServiceImpl<FeedFansMapper, FeedFans> implements FeedFansService {

	@Autowired
	private FriendCacheManger friendCacheManger;

	@Autowired
	private FanoutSender fanoutSender;

	@Autowired
	private IFriendClient friendClient;

	@Autowired
	private IAppUserClient appUserClient;

	@Override
	public FeedFans getFeedFans(Long feedUserId, Long fansUserId) {
        return lambdaQuery()
                .eq(FeedFans::getFeedUserId, feedUserId)
                .eq(FeedFans::getFansUserId, fansUserId)
                .one();
    }

	@Override
	public List<Long> getFeedFans(Long feedUserId) {
		return lambdaQuery().eq(FeedFans::getFeedUserId,feedUserId).eq(FeedFans::getIsSubscribe,2).list().stream().map(FeedFans::getFansUserId).collect(Collectors.toList());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "FeedFansSubscribeLock:", param = "#fansUserId")
	public Boolean subscribe(Long feedUserId, Long fansUserId, Integer subscribe) {
		if (feedUserId.equals(fansUserId)) {
			return false;
		}
		ImUser user = PGTalkUserCache.getImUser(feedUserId);
		if (Func.isEmpty(user)) {
			return false;
		}
		FeedFans fans = getFeedFans(feedUserId, fansUserId);
		boolean isNew = false;
        if (fans == null) {
            fans = new FeedFans()
                    .setFeedUserId(feedUserId)
                    .setFansUserId(fansUserId);
			isNew = true;
        }
        fans.setSubscribeTime(LocalDateTime.now());
        fans.setIsSubscribe(subscribe);
		boolean saveOrUpdate = saveOrUpdate(fans);
		if (saveOrUpdate) {
			// 好友追蹤 更新看好友動態權限
			friendClient.updateFriendFeedPrivate(1, fansUserId, feedUserId);
			if (isNew) {
				fanoutSender.sendFeedSubscribeMsg(fans);
			}
		}
		return saveOrUpdate;
    }

    @Transactional
    @Override
    public boolean unSubscribe(Long feedUserId, Long fansUserId) {
        FeedFans fans = getFeedFans(feedUserId, fansUserId);
        if (fans == null) {
            return true;
        }
        fans.setIsSubscribe(0);
		boolean update = updateById(fans);
		if (update) {
			// 好友追蹤 更新看好友動態權限
			friendClient.updateFriendFeedPrivate(0, fansUserId, feedUserId);
		}
		return update;
    }

    @Override
    public List<FeedFans> getFeedFansList(Long feedUserId) {
        return baseMapper.selectFeedFansList(feedUserId);
    }

    @Override
    public Set<Long> getFeedFansUserIdList(Long feedUserId) {
        return getFeedFansList(feedUserId).stream().map(FeedFans::getFansUserId).collect(Collectors.toSet());
    }

    @Override
    public boolean isSubscribe(Long feedUserId, Long fansUserId) {
        FeedFans feedFans = getFeedFans(feedUserId, fansUserId);
        if (feedFans == null) {
            return false;
        }
        return feedFans.getIsSubscribe() != 0;
    }

	/**
	 * 自己追踪的用户
	 * @param fansUserId 粉丝ID
	 * @return
	 */
	@Override
    public Set<Long> getSubscribeUserIdList(Long fansUserId) {
//		List<FeedFans> feedFans = baseMapper.selectList(new QueryWrapper<>(new FeedFans().setFansUserId(fansUserId).setIsSubscribe(1)));
		List<FeedFans> feedFans = baseMapper.selectSubscribeUserIdList(fansUserId);
		if (feedFans == null) {
            return new HashSet<>();
        }
        return feedFans.stream().map(FeedFans::getFeedUserId).collect(Collectors.toSet());
    }

    @Override
    public List<FeedSubscribe> getFeedSubscribeList(PageDTO pageDTO, Long fansUserId) {
        Page<VoiceChatSubscribe> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        return baseMapper.getFeedSubscribeList(page, fansUserId);
    }

    public List<FeedFans> getFeedFansList(List<Long> feedUserList, Long fansUser) {
        return list(new QueryWrapper<>(new FeedFans().setFansUserId(fansUser)).in("feed_user_id", feedUserList));
    }

    @Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "FeedFansSubscribeLock:", param = "#fansUserId")
	public boolean subscribeUsers(String ids, long fansUserId) {
        if (StringUtils.isNotBlank(ids)) {
			List<Long> feedUserList = Arrays.asList(Func.splitTrim(ids, ","))
				.parallelStream()
				.filter(userId -> !userId.equals(fansUserId + ""))
				.map(Func::toLong)
				.collect(Collectors.toList());
			Set<FeedFans> activityFeedFans = new HashSet<>();
			List<FeedFans> feedFansList = getFeedFansList(feedUserList, fansUserId);
            Map<Long, FeedFans> feedFansMap = feedFansList.stream().collect(Collectors.toMap(FeedFans::getFeedUserId, a -> a, (k1, k2) -> k1));
			Set<FeedFans> fansSet = new HashSet<>();
			for (Long feedUserId : feedUserList) {
				FeedFans fans = feedFansMap.get(feedUserId);
				if (fans == null) {
					fans = new FeedFans()
						.setFeedUserId(feedUserId)
						.setFansUserId(fansUserId);
					activityFeedFans.add(fans);
				}
				fans.setSubscribeTime(LocalDateTime.now());
				fans.setIsSubscribe(1);
				fansSet.add(fans);
			}
			if (fansSet.size() > 0) {
				saveOrUpdateBatch(fansSet);
			}
			if (activityFeedFans.size() > 0) {
				for (FeedFans feedFans : activityFeedFans) {
					// TalkMoney活动
					fanoutSender.sendFeedSubscribeMsg(feedFans);
				}
			}
        }
        return true;
    }

    @Override
    public Integer statisticsFansNum(Long userId) {
        return this.count(Wrappers.<FeedFans>lambdaQuery().eq(FeedFans::getFeedUserId, userId).and(i ->i.eq(FeedFans::getIsSubscribe, 1).or().eq(FeedFans::getIsSubscribe,2)));
    }

	@Override
	public Integer statisticsFollowNum(Long userId) {
		return this.count(Wrappers.<FeedFans>lambdaQuery().eq(FeedFans::getFansUserId, userId).and(i ->i.eq(FeedFans::getIsSubscribe, 1).or().eq(FeedFans::getIsSubscribe,2)));
	}

	@Override
	public List<FeedSubscribe> getFriendFeedSubscribeList(PageDTO pageDTO, Long userId, Long destId) {
		// 好友列表
		Set<Long> friendIds = friendCacheManger.getFriendList(userId);
		// 自己追踪的用户
		Set<Long> subscribeIds = getSubscribeUserIdList(userId);
		Page<VoiceChatSubscribe> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<FeedSubscribe> list = baseMapper.getFeedSubscribeUserList(page, destId);
		for (FeedSubscribe feedSubscribe : list) {
			if (feedSubscribe.getUserId() == userId || friendIds.contains(feedSubscribe.getUserId())) {
				// 好友或自己
				feedSubscribe.setSubscribeStatus(2);
			} else if (subscribeIds.contains(feedSubscribe.getUserId())) {
				// 追踪
				feedSubscribe.setSubscribeStatus(1);
			}
		}
		return list;
	}

	@Override
	@GlobalTransactional
	public FeedFans enablePush(Long feedUserId, Long fansUserId, Integer isSubscribe) {
		if (IsEnable.notEnabled.getCode().equals(isSubscribe)) {
			unSubscribe(feedUserId, fansUserId);
		} else {
			subscribe(feedUserId, fansUserId, isSubscribe);
		}
		return new FeedFans().setFeedUserId(feedUserId).setFansUserId(fansUserId).setIsSubscribe(isSubscribe);
	}

	@Override
	public boolean unSubscribeByDelFriend(Long feedUserId, Long fansUserId) {
		return this.lambdaUpdate().set(FeedFans::getIsSubscribe, 0)
			.eq(FeedFans::getFeedUserId, feedUserId).eq(FeedFans::getFansUserId, fansUserId).or().eq(FeedFans::getFeedUserId, fansUserId).eq(FeedFans::getFansUserId, feedUserId).update();
	}
}
