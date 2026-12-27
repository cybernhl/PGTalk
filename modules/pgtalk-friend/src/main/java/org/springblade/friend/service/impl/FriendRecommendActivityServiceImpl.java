package org.springblade.friend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.friend.FriendCacheManger;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.utils.Func;
import org.springblade.friend.service.FriendRecommendActivityService;
import org.springblade.friend.service.FriendRecommendRecordService;
import org.springblade.friend.service.FriendService;
import org.springblade.friend.utils.MessageFactory;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.friend.entity.FriendRecommendActivity;
import org.springblade.im.friend.entity.FriendRecommendRecord;
import org.springblade.im.mapper.FriendRecommendActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.enums.Sex;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 推荐好友活动 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
@Slf4j
@Service
public class FriendRecommendActivityServiceImpl extends ServiceImpl<FriendRecommendActivityMapper, FriendRecommendActivity> implements FriendRecommendActivityService {

    @Autowired
    private FriendRecommendRecordService friendRecommendRecordService;

    @Autowired
    private IAppUserClient appUserClient;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private MessageFactory msgFactory;

    @Autowired
    private FriendService friendService;

	@Autowired
	private FriendCacheManger friendCacheManger;

	@Autowired
	private IFeedClient feedClient;

    @Override
    public FriendRecommendActivity getRecommendActivityList() {
        List<FriendRecommendActivity> list = baseMapper.selectList(Wrappers.<FriendRecommendActivity>lambdaQuery().eq(FriendRecommendActivity::getStatus, 1).orderByDesc(FriendRecommendActivity::getId));
        LocalDateTime now = LocalDateTime.now();
        for (FriendRecommendActivity activity : list) {
            if (activity.getStartTime().isBefore(now) && activity.getEndTime().isAfter(now)) {
                return activity;
            }
        }
        return null;
    }

    public boolean isRecommend(Long userId) {
        List<FriendRecommendRecord> list = friendRecommendRecordService.getRecommendFriend(userId);
        return list != null && list.size() > 0;
    }

    @Override
    public boolean checkRecommendActivity(Long userId, Long createTime) {
        if (isRecommend(userId)) {
            return false;
        }
        FriendRecommendActivity activity = getRecommendActivityList();
        if (activity == null) {
            return false;
        }
        long begTime = activity.getStartTime().toInstant(ZoneOffset.of("+8")).toEpochMilli();
        long endTime = activity.getEndTime().toInstant(ZoneOffset.of("+8")).toEpochMilli();
        return createTime >= begTime && createTime <= endTime;
    }

    @Override
    public List<Map<String, Object>> getFriendRecommendList(Long userId, Integer sex) {
		ImUser user = PGTalkUserCache.getImUser(userId);
        FriendRecommendActivity activity = getRecommendActivityList();
        if (activity == null) {
            return new ArrayList<>();
        }
        if (isRecommend(user.getId())) {
            return new ArrayList<>();
        }
        long createTime = user.getCreateTime();
        long begTime = activity.getStartTime().toInstant(ZoneOffset.of("+8")).toEpochMilli();
        long endTime = activity.getEndTime().toInstant(ZoneOffset.of("+8")).toEpochMilli();
        if (createTime < begTime || createTime > endTime) {
            return new ArrayList<>();
        }
        List<Integer> sexList = new ArrayList<>();
        if (sex == null || sex == Sex.NONE.getValue()) {
            sexList.add(Sex.FEMALE.getValue());
            sexList.add(Sex.MALE.getValue());
        } else {
            sexList.add(sex);
        }
        return baseMapper.selectFriendRecommendList(activity.getId(), user.getId(), sexList);
    }

	@Override
	public List<Map<String, Object>> asyncAddFriendList(Long userId, List<Long> userIdList) {
		Integer friendLimit = friendService.getFriendLimit();
		Iterator<Long> iterator = userIdList.iterator();
		while (iterator.hasNext()) {
			Long friendId = iterator.next();
			if (userId.equals(friendId)) {
				continue;
			}
			ImUser destUser = PGTalkUserCache.getImUser(friendId);
			if (Func.isNotEmpty(destUser)) {
				Integer currentNum = friendService.sumFriendNum(friendId);
				if (currentNum >= friendLimit) {
					iterator.remove();
					continue;
				}
				addFriend(userId, friendId);
				friendCacheManger.addFriends(userId, friendId);
				friendCacheManger.addFriends(friendId, userId);
				ImUser user = PGTalkUserCache.getImUser(userId);
				if (Func.isNotEmpty(user)) {
					ImMessage msg = msgFactory.friendNotice(userId, friendId, user);
					producerManger.sendForwardAndStoreMsg(msg, friendId);
					// 通知我自己加好友成功
					msg.setContent("{\"name\":\"" + destUser.getName() + "\",\"headUrl\":\"" + destUser.getHeadUrl() + "\"}");
					producerManger.sendForwardAndStoreMsg(msg, userId);
				}
			} else {
				log.error("用户不存在，{}", friendId);
			}
		}
		return friendService.getFriendInfoListByIdList(userId, userIdList);
	}

	@Transactional
	public void addFriend(Long userId, Long friendId) {
		friendService.addFriend(userId, friendId, true);
		//朋友圈相互關注
		feedClient.subscribe(userId,friendId);
		friendRecommendRecordService.saveRecommendFriendRecord(userId, friendId);
	}
}
