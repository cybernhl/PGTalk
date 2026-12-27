package org.springblade.friend.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.constant.RedisConstant;
import org.springblade.common.cache.friend.FriendCacheManger;
import org.springblade.common.cache.friend.FriendManager;
import org.springblade.common.cache.msg.MsgManager;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.vo.AppUserVO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.friend.model.vo.AppFriendVO;
import org.springblade.friend.sender.FanoutSender;
import org.springblade.friend.service.FriendMarkService;
import org.springblade.friend.service.FriendRequestService;
import org.springblade.friend.service.FriendService;
import org.springblade.friend.utils.MessageFactory;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.mapper.FriendMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.*;

/**
 * <p>
 * 好友列表 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
@Slf4j
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements FriendService {

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private IFeedClient feedClient;

	@Autowired
	private MessageFactory msgFactory;

	@Autowired
	private IAppUserClient appUserClient;

	@Autowired
	private FriendCacheManger friendCacheManger;

	@Autowired
	private FriendMarkService friendMarkService;

	@Autowired
	private StringRedisTemplate stringRedisTemplate;


	@Autowired
	private FriendManager friendManger;

	@Autowired
	private MsgManager msgManager;

	@Autowired
	private FriendRequestService friendRequestService;

	@Autowired
	private FanoutSender fanoutSender;

	@Autowired
	private FriendExtendService friendExtendService;

	@Autowired
	private IGroupClient groupClient;

	/**
	 * 获取我拉黑的好友和拉黑我的好友ids
	 * 和我不可以看 还有我 不看的好友ids
	 *
	 * @param userId
	 * @return
	 */
	@Override
	public Set<Long> getUserBlackList(long userId) {
		return getUserBlackList(userId, false);
	}

	/**
	 * 获取我拉黑的好友和拉黑我的好友ids
	 * 和我不可以看 还有我 不看的好友ids
	 *
	 * @param userId
	 * @param isShow true 获取我不看的好友 false 对方不看我的好友
	 * @return
	 */
	@Override
	public Set<Long> getUserBlackList(long userId, boolean isShow) {
		List<Long> list = baseMapper.selectBlackListByFriend(userId);
		List<Long> fList = baseMapper.selectBlackListWithMe(userId);
		List<Long> feedlist;
		if (isShow) {
			// 我不看的好友
			feedlist = baseMapper.selectMyFeedPrivList(userId);
		} else {
			// 对方不看我的好友
			feedlist = baseMapper.selectFeedPrivList(userId);
		}
		// 好友不让我看
		List<Long> ufeedlist = baseMapper.selectFriendFeedPrivList(userId);
		Set<Long> data = new HashSet<>();
		data.addAll(list);
		data.addAll(fList);
		data.addAll(feedlist);
		data.addAll(ufeedlist);
		return data;
	}

	@Override
	public List<Friend> getFriends(long userId) {
		List<Friend> friends = baseMapper.selectFriendList(userId);
		for (Friend friend : friends) {
			friendCacheManger.addFriends(userId, friend.getFriendId());
		}
		return friends;
	}

	@Override
	public List<Long> getFriendIdList(long userId) {
		return baseMapper.selectFriendIdList(userId);
	}

	/***
	 *
	 * @Title: isStarFriend
	 * @Description: 是否是星标好友
	 * @param @param userId
	 * @param @param friendId
	 * @param @return    参数
	 * @return Integer    返回类型
	 * @throws
	 */
	@Override
	public Integer isStarFriend(Long userId, Long friendId) {
		int flag = 0;
		Friend friend = baseMapper.selectFriend(userId, friendId);
		if (friend != null && friend.getIsStarFriend() == 1) {
			flag = 1;
		}
		return flag;
	}

	/***
	 *
	 * @Title: setStarFriend
	 * @Description: 标记为星标好友
	 * @param @param userId
	 * @param @param friendId
	 * @param @return    参数
	 * @return Integer    返回类型
	 * @throws
	 */
	@Override
	public Integer setStarFriend(Long userId, Long friendId) {
		Friend friend = baseMapper.selectFriend(userId, friendId);
		if (friend != null) {
			Integer isStarFriend = friend.getIsStarFriend();
			boolean update = this.lambdaUpdate().eq(Friend::getId, friend.getId())
				.set(isStarFriend > 0, Friend::getIsStarFriend, 0)
				.set(isStarFriend == 0, Friend::getIsStarFriend, 1).update();
			if (update) {
				return 1;
			}
		} else {
			return -1;
		}
		return 0;
	}

	@Override
	public Integer isReceiveTip(Long userId, Long friendId) {
		Friend firend = baseMapper.selectFriend(userId, friendId);
		if (firend != null) {
			return firend.getReceiveTip();
		} else {
			return null;
		}
	}

	/**
	 * 获取好友关键信息
	 *
	 * @param userId
	 * @param friendId
	 * @return
	 */
	@Override
	public Map<String, Object> getFeedAuth(long userId, long friendId) {
		Map<String, Object> res = baseMapper.selectFeedAuth(userId, friendId);
		HashMap<String, Object> result = new HashMap<>();
		if (res == null) {
			result.put("feedPrivUser", "0");
			result.put("feedPrivFriend", "0");
			result.put("isBlack", "0");
			result.put("remark", "");
			result.put("snapchat", "0");
			result.put("screen", "0");
			result.put("fscreen", "0");
			return result;
		}
		JSONObject json = JSON.parseObject(JSON.toJSONString(res, SerializerFeature.WriteNullStringAsEmpty));
		result.put("feedPrivUser", json.getOrDefault("feedPrivUser", "0"));
		result.put("feedPrivFriend", json.getOrDefault("feedPrivFriend", "0"));
		result.put("isBlack", json.getOrDefault("isBlack", "0"));
		result.put("remark", json.getOrDefault("remark", ""));
		result.put("snapchat", json.getOrDefault("snapchat", "0"));
		result.put("screen", json.getOrDefault("screen", "0"));
		result.put("fscreen", json.getOrDefault("fscreen", "0"));
		return result;
	}

	@Override
	public AppFriendVO getFeedAuth(long userId, long friendId, AppFriendVO friendVO) {
		Map<String, Object> res = baseMapper.selectFeedAuth(userId, friendId);
		if (res == null) {
			friendVO.setFeedPrivUser(0);
			friendVO.setFeedPrivFriend(0);
			friendVO.setIsBlack(0);
			friendVO.setSnapchat(0);
			friendVO.setFscreen(0);
			friendVO.setScreen(0);
			friendVO.setRemark("");
			return friendVO;
		}
		friendVO.setFeedPrivUser(Func.toInt(res.getOrDefault("feedPrivUser", 0)));
		friendVO.setFeedPrivFriend(Func.toInt(res.getOrDefault("feedPrivFriend", 0)));
		friendVO.setIsBlack(Func.toInt(res.getOrDefault("isBlack", 0)));
		friendVO.setSnapchat(Func.toInt(res.getOrDefault("snapchat", 0)));
		friendVO.setFscreen(Func.toInt(res.getOrDefault("fscreen", 0)));
		friendVO.setScreen(Func.toInt(res.getOrDefault("screen", 0)));
		friendVO.setRemark(Func.toStr(res.getOrDefault("remark", "")));
		return friendVO;
	}

	@Override
	public int updateFrindGroupByGroupId(Long updateGroupId, Long whereUserId, Long whereGroupId) {
		return baseMapper.updateFriendGroup(updateGroupId, whereUserId, whereGroupId);
	}

	@Override
	public int updateFriendGroup(Long updateGroupId, Long whereUserId) {
		return baseMapper.updateFriendGroup(updateGroupId, whereUserId, null);
	}

	@Override
	public List<Map<String, Object>> getFriendInfo(Long userId, Long groupId) {
		return baseMapper.selectFriendInfo(userId, groupId);
	}

	@Override
	public int updateFriendReceiveTip(Integer receiveTip, Long userId, Long friendId) {
		int row = baseMapper.updateFriendReceiveTip(receiveTip, userId, friendId);
		friendManger.updateFriendReceive(friendId, userId, receiveTip);
		return row;
	}

	@Override
	public List<Map<String, Object>> getFriendInfoList(long userId) {
		return baseMapper.selectFriendInfoList(userId, null);
	}

	@Override
	public List<Map<String, Object>> getFriendInfoListByIdList(long userId, List<Long> userIdList) {
		return baseMapper.selectFriendInfoList(userId, userIdList);
	}

	@Override
	public List<Map<String, Object>> cacheFriendInfo(long userId) {
		long startTime = System.currentTimeMillis();
		List<Map<String, Object>> friendsInfo = getFriendInfoList(userId);
		List<String> list = Lists.newArrayList();
		for (Map<String, Object> friend : friendsInfo) {
			long friendId = Long.parseLong(friend.getOrDefault("id", 0).toString());
			friend.put("isOfficial", 0);
			list.add(String.valueOf(friendId));
		}
		if (list.size() > 0) {
			String key = RedisConstant.USER_FRIENDS + userId;
			stringRedisTemplate.opsForSet().add(key, list.toArray(new String[list.size()]));
		}
		log.info("处理好友缓存====={}", System.currentTimeMillis() - startTime);
		return friendsInfo;
	}

	@Override
	public List<Map<String, Object>> getFriendList(long userId) {
		List<Map<String, Object>> list = this.cacheFriendInfo(userId);
		return list;
	}


	@Override
	public boolean updateFriendBlackFromDatabase(Long userId, Long friendId, Integer isBlack) {
		return this.lambdaUpdate().set(Friend::getIsStarFriend, 0).set(Friend::getIsBlack, isBlack).eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).update();
	}

	/**
	 * 获取黑名单
	 *
	 * @param userId
	 * @return
	 */
	@Override
	public List<Map<String, Object>> getBlackListFromDatabase(long userId) {
		return baseMapper.selectBlackList(userId);
	}

	/**
	 * 移出 黑名单
	 *
	 * @param userId
	 * @param destId
	 * @return
	 */
	@Override
	public boolean removeBlack(long userId, long destId) {
		boolean update = updateFriendBlackFromDatabase(userId, destId, 0);
		friendManger.updateFriendBlack(destId, userId, false);
		return update;
	}


	@Transactional
	@Override
	public void delFriend(long userId, long destId) throws IOException {
		// 删除好友
		deleteFriendFromDatabase(userId, destId);
		deleteFriendFromDatabase(destId, userId);
		// 删除置顶
		appUserClient.deleteTop(userId, destId, 1);
		appUserClient.deleteTop(destId, userId, 1);

		friendManger.removeFriend(userId, destId);
		friendManger.removeFriend(destId, userId);

		//删除好友缓存
		friendCacheManger.deleteFriend(userId, destId);

		// 删除相互的朋友圈
		feedClient.deleteFriendFeed(userId, destId);

		// 移除群組邀請記錄
		groupClient.deleteUserGroupRequest(userId, destId);

		ImMessage msg = msgFactory.delFriendNotice(userId, destId);
		producerManger.sendForwardAndStoreMsg(msg, destId);

		//	删除我的好友通知
		producerManger.sendForwardAndStoreMsg(msg, userId);

		// 清空好友离线会话
		msgManager.cleanSession(userId, destId, IMConstants.MSG_FROM_P2P);
		msgManager.cleanSession(destId, userId, IMConstants.MSG_FROM_P2P);

		// 移除好友标签
		friendMarkService.removeMarkFriend(userId, destId);

		// 移除好友申請記錄
		friendRequestService.deleteFriendRequest(userId, destId);
		friendRequestService.deleteFriendRequest(destId, userId);

		//取消追蹤
		feedClient.unSubscribe(userId,destId);
	}

	public boolean deleteFriendFromDatabase(long userId, long friendId) {
		return this.update(Wrappers.<Friend>lambdaUpdate().set(Friend::getIsFriend, 0).eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId));
	}

	@Override
	public void logoutAccountByDeleteFriend(Long userId) {

		// 更新好友關係
		deleteFriend(userId);

		// 移除好友标签
		friendMarkService.deleteFriendMarkByUserId(userId);

		// 移除好友請求
		friendRequestService.deleteFriendRequest(userId);

		Set<Long> friendList = friendCacheManger.getFriendList(userId);
		friendList.parallelStream().forEach(item -> {
			// 移除好友緩存
			friendManger.removeFriend(item, userId);
			friendCacheManger.deleteFriend(userId, item);
			// 通知用戶刪除好友
			ImMessage msg = msgFactory.delFriendNotice(userId, item);
			producerManger.sendForwardAndStoreMsg(msg, item);
		});

		// 清空用戶離線會話
		msgManager.cleanUserSessions(userId);
		msgManager.accountDeletionClearSession(userId, new ArrayList<>(friendList), IMConstants.MSG_FROM_P2P);

		// 延遲移除用戶好友緩存
		friendManger.removeUserFriend(userId);
		friendCacheManger.deleteFriend(userId);
	}

	/**
	 * 賬戶註銷刪除好友
	 * @param userId
	 * @return
	 */
	private void deleteFriend(Long userId) {
		this.lambdaUpdate().set(Friend::getIsFriend, 0).eq(Friend::getUserId, userId).or().eq(Friend::getFriendId, userId).update();
	}

	@Override
	@RedisLock(value = "RequestFriendLock:", param = "#userId")
	public Result requestFriend(Long userId, long destId, String applyRemark) {
		if (userId == destId) {
			return Result.createFail(TipConstant.NO_ADD_MYSELF_AS_FRIEND);
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		// 如果 是人，
		// 查询目标用户
		ImUser destUser = PGTalkUserCache.getImUser(destId);
		if (Func.isEmpty(destUser)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		if (destUser.getNeedAuth() == null) {
			destUser.setNeedAuth(0);
			appUserClient.updateUser(destUser);
		}

		Integer friendLimit = getFriendLimit();
		Integer selfNum = this.sumFriendNum(user.getId());
		if (selfNum >= friendLimit) {
			// 好友达到上限
			return Result.createFail(TipConstant.FRIEND_LIMIT);
		}
		Integer friendNum = this.sumFriendNum(destId);
		if (friendNum >= friendLimit) {
			// 对方好友达到上限
			return Result.createFail(TipConstant.OTHER_SIDE_FRIEND_LIMIT);
		}
		//已是好友,請勿重複添加
		Friend friend = getFriendFromDatabase(user.getId(), destUser.getId(), 1);
		if (Func.isNotEmpty(friend)) {
			return Result.createFail(TipConstant.IS_FRIEND_NOT_ADD_AGAIN);
		}

		if (destUser.getNeedAuth() == 0) {
			// 对方不需要认证时，直接加双方为好友
			boolean isNew = addFriend(user.getId(), destId, true);

			ImMessage msg = msgFactory.friendNotice(user.getId(), destId, user);
			producerManger.sendForwardAndStoreMsg(msg, destId);

			// 通知我自己加好友成功
			msg.setContent(Func.toJson(Kv.create().set("name", destUser.getNickName()).set("headUrl", destUser.getHeadUrl())));
			producerManger.sendForwardAndStoreMsg(msg, user.getId());

			friendRequestService.saveOrUpdateFriendRequest(userId, destId, 1, applyRemark);

			friendExtendService.addFriendAfter(destUser, user);

			if (isNew) {
				// 加好友奖励
				Friend f = new Friend();
				f.setUserId(user.getId());
				f.setFriendId(destId);
				fanoutSender.sendFriendMsg(f);
			}
			//朋友圈相互關注
			feedClient.subscribe(userId,destId);
			// 自动为好友
			return Result.createSimpleSuccess(2, TipConstant.SUCCESS);
		} else {
			friendRequestService.saveOrUpdateFriendRequest(user.getId(), destId, 0, applyRemark);
			ImMessage msg = msgFactory.friendReqNotice(user.getId(), destId, user);
			producerManger.sendForwardAndStoreMsg(msg, destId);
			// 已发送等待对方同意
			return Result.createSimpleSuccess(1, TipConstant.SUCCESS);
		}
	}

	@Override
	public boolean addFriend(long userId, long destId, boolean isDouble) {
		boolean isNew = false;
		Friend friend = getFriendFromDatabase(userId, destId, null);
		if (friend == null) {
			friend = new Friend();
			friend.setFriendId(destId);
			friend.setIsBlack(0);
			friend.setIsFriend(1);
			friend.setReceiveTip(1);
			friend.setUserId(userId);
			friend.setCreateTime(System.currentTimeMillis());
			isNew = true;
		}
		if (isDouble) {
			friend.setIsFriend(1);
		} else {
			friend.setIsFriend(0);
		}
		friend.setCreaterId(userId);
		this.saveOrUpdate(friend);

		Friend friend2 = getFriendFromDatabase(destId, userId, null);
		if (friend2 == null) {
			friend2 = new Friend();
			friend2.setUserId(destId);
			friend2.setFriendId(userId);
			friend2.setIsBlack(0);
			friend2.setReceiveTip(1);
			friend2.setCreateTime(System.currentTimeMillis());
		}
		if (isDouble) {
			friend2.setIsFriend(1);
		} else {
			friend2.setIsFriend(0);
		}
		friend2.setCreaterId(userId);
		this.saveOrUpdate(friend2);

		friendCacheManger.setFriends(userId, destId);

		return isNew;
	}

	/**
	 * 好友交集
	 *
	 * @param userId
	 * @param friendId
	 * @return
	 */
	@Override
	public Set<String> getMixFriend(long userId, long friendId, long replyUserId) {
		if (replyUserId > 0) {
			getFriends(replyUserId);
		}
		return friendCacheManger.getMixFriend(userId, friendId, replyUserId);
	}

	@Override
	public boolean updateFriendRemarkFromDatabase(long userId, long friendId, String remark) {
		return this.lambdaUpdate().eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).set(Friend::getRemark, remark).update();
	}

	@Override
	public boolean updateFriendRemark(Long userId, long friendId, String remark) {
		ImUser user = PGTalkUserCache.getImUser(friendId);
		if (Func.isEmpty(user)) {
			return false;
		}
		boolean update = updateFriendRemarkFromDatabase(userId, friendId, remark);
		if (update) {
			friendManger.updateFriendRemark(friendId, userId, StringUtils.isBlank(remark) ? user.getName() : remark);
		}
		return update;
	}

	@Override
	public boolean updateFriendIsFriend(long userId, long friendId, Integer isFriend) {
		return this.lambdaUpdate().eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).set(Friend::getIsFriend, isFriend).update();
	}

	@Override
	public boolean updateFriendSnapchat(long userId, long friendId, Integer opt) {
		return this.lambdaUpdate().eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).set(Friend::getSnapchat, opt).update();

	}

	@Override
	public boolean updateFriendScreen(long userId, long friendId, Integer opt) {
		boolean update = this.lambdaUpdate().eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).set(Friend::getScreen, opt).update();
		if (update) {
			ImUser user = PGTalkUserCache.getImUser(userId);
			HashMap<String, Object> content = new HashMap<>();
			content.put("destId", friendId);
			content.put("fromId", userId);
			content.put("screen", opt);
			ImMessage message = msgFactory.screenNotice(userId, friendId, user, JSONObject.toJSONString(content));
			producerManger.sendForwardAndStoreMsg(message, friendId);
		}
		return update;
	}

	@Override
	public Friend getFriendFromDatabase(long userId, long destId, Integer isFriend) {
		return this.lambdaQuery().eq(Friend::getUserId, userId).eq(Friend::getFriendId, destId).eq(Objects.nonNull(isFriend), Friend::getIsFriend, isFriend).one();
	}

	@Override
	public boolean updateFriendUfeedPriv(int priv, long userId, long friendId) {
		return this.lambdaUpdate().eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).set(Friend::getUfeedPriv, priv).update();
	}

	@Override
	public boolean updateFriendfeedPriv(int priv, long userId, long friendId) {
		return this.lambdaUpdate().eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId).set(Friend::getFeedPriv, priv).update();
	}

	/**
	 * 检测两个账户还是不是好友
	 *
	 * @param userId
	 * @param destId
	 * @return
	 */
	@Override
	public boolean isFriend(long userId, long destId) {
		try {
			Friend friend = getFriendFromDatabase(userId, destId, 1);
			Friend ufriend = getFriendFromDatabase(destId, userId, 1);
			if (friend != null && ufriend != null) {
				return true;
			}
		} catch (Exception e) {
			log.error(e.getMessage(), e);
		}
		return false;
	}

	@Override
	public Result<PgPage<Map<String, Object>>> getMutualFriends(long userId, long destId, int pageNo) {
		// 好友交集
		Set<String> friend = getMixFriend(userId, destId, 0);
		IPage<Map<String, Object>> page = new Page<>(pageNo, 5);
		if (friend.isEmpty()) {
			return Result.createSuccessData(PgPage.of(page));
		}
		return Result.createSuccessData(PgPage.of(appUserClient.getUserMap(Func.join(friend), pageNo).getData()));
	}

	@Override
	public List<Map<String, Object>> getTodayFriend(Long userId) {
		Date date = DateUtils.getStartTime(new Date());
		return baseMapper.selectFriendListByTime(date.getTime(), userId);
	}

	@Override
	public Integer sumFriendNum(long userId) {
		return baseMapper.selectCount(Wrappers.<Friend>lambdaQuery().eq(Friend::getFriendId, userId).eq(Friend::getIsFriend, 1));
	}

	@Override
	public Integer getFriendLimit() {
		String friendLimit = ParamCache.getValue(SysConfigEnum.好友人数上限.getCode());
		if (StringUtils.isBlank(friendLimit)) {
			return 2000;
		}
		return Integer.valueOf(friendLimit);
	}

	@Override
	@RedisLock(value = "AcceptFriendRequestLock:", param = "#userId")
	public Result acceptRequest(int destType, Long userId, long destId, Integer operateType) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return Result.createFail(TipConstant.USER_NOT_EXIT);
		}
		if (destType == 1) {
			if (operateType == 1) {

				Friend friend = getFriendFromDatabase(user.getId(), destId, 1);
				if (Func.isNotEmpty(friend)) {
					return Result.createFail(TipConstant.IS_FRIEND_NOT_ADD_AGAIN);
				}

				boolean isNew = addFriend(user.getId(), destId, true);

				ImUser imUser = PGTalkUserCache.getImUser(destId);

				// 发送好友通知
				ImMessage msg = msgFactory.acceptFriendNotice(userId, destId, user);
				producerManger.sendForwardAndStoreMsg(msg, destId);

				// 通知自己好友添加成功
				msg = msgFactory.acceptFriendNotice(destId, userId, imUser);
				producerManger.sendForwardAndStoreMsg(msg, userId);

				friendExtendService.addFriendAfter(user, imUser);

				if (isNew) {
					// 加好友奖励
//					activityConsumerClient.processingTalkMoneyActivity(destId, user.getId(), ActivityType.站内交友.getCode());
//					activityConsumerClient.processingTalkMoneyActivity(user.getId(), destId, ActivityType.站内交友.getCode());
					Friend f = new Friend();
					f.setUserId(user.getId());
					f.setFriendId(destId);
					fanoutSender.sendFriendMsg(f);
				}
				//朋友圈相互關注
				feedClient.subscribe(userId,destId);
				friendRequestService.updateFriendRequest(destId, userId, 1);
			} else {
				// 通知对方好友申请被拒绝
				friendRequestService.updateFriendRequest(destId, userId, 2);
				ImMessage msg = msgFactory.rejectFriendNotice(userId, destId, user);
				producerManger.sendForwardAndStoreMsg(msg, destId);
			}
			AppUserVO userVO = new AppUserVO();
			BeanUtils.copyProperties(user, userVO);
			return Result.createSuccessData(userVO);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Override
	public  List<Long> getFriendNoLimit(Long userId, List<Long> userIdList) {
		//過濾是好友的
		HashSet<Long> set1 = new HashSet<>(baseMapper.selectFriendIdList(userId));
		HashSet<Long> set = new HashSet(userIdList);
		set.removeAll(set1);
		//過濾已經申請過好友記錄的
		HashSet<Long> set2 = new HashSet<>(friendRequestService.getFriendIdList(userId));
		set.removeAll(set2);
		//過濾好友超過2000人的id
		HashSet<Long> set3 = new HashSet<>(baseMapper.selectFriendCountList());
		set.removeAll(set3);
		return new ArrayList<>(set);
	}

	/**
	 * 批量添加手機通訊錄
	 *
	 * @param userId
	 * @throws IOException
	 */
	@Override
	public Result bulkAddFriend(Long userId, String applyRemark, List<Long> userIdList) {
		/**
		 * 1.先查出好友沒有到達上限的用戶並且過濾已經是好友的用戶
		 * 2.通過沒有到達上限的用戶去查用戶表
		 * 3.通過needAuth分組 0 直接通過 1 需要申請
		 */
		//查出可添加的好友
		List<Long> friendNoLimit = getFriendNoLimit(userId, userIdList);
		//好友上限數
		Integer friendLimit = getFriendLimit();
		//自己上限
		ImUser imUser = PGTalkUserCache.getImUser(userId);
		Integer selfNum = this.sumFriendNum(userId);
		if (selfNum >= friendLimit) {
			//好友上綫
			return Result.createFail(TipConstant.FRIEND_LIMIT);
		}
		Iterator<Long> iterator = friendNoLimit.iterator();
		while (iterator.hasNext()) {
			Long friendId = iterator.next();
			ImUser destUser = PGTalkUserCache.getImUser(friendId);
			if (destUser.getNeedAuth() == 0) {
				//對方不需要驗證，直接添加好友
				boolean isNew = addFriend(userId, friendId, true);

				ImMessage msg = msgFactory.friendNotice(userId, friendId, imUser);
				producerManger.sendForwardAndStoreMsg(msg, friendId);

				// 通知我自己加好友成功
				msg.setContent(Func.toJson(Kv.create().set("name", destUser.getNickName()).set("headUrl", destUser.getHeadUrl())));
				producerManger.sendForwardAndStoreMsg(msg, userId);

				friendRequestService.saveOrUpdateFriendRequest(userId, friendId, 1, applyRemark);

				friendExtendService.addFriendAfter(imUser, destUser);

				if (isNew) {
					Friend f = new Friend();
					f.setUserId(userId);
					f.setFriendId(friendId);
					fanoutSender.sendFriendMsg(f);
				}
				//朋友圈相互關注
				feedClient.subscribe(userId,friendId);
			} else {
				friendRequestService.saveOrUpdateFriendRequest(userId, friendId, 0, applyRemark);
				ImMessage msg = msgFactory.friendReqNotice(userId, friendId, imUser);
				producerManger.sendForwardAndStoreMsg(msg, friendId);
			}
		}
		// 已发送等待对方同意
		return Result.createSimpleSuccess(1, TipConstant.SUCCESS);
	}

	@Override
	public Integer statisticsFriendNum(Long userId) {
		return this.count(Wrappers.<Friend>lambdaQuery().eq(Friend::getUserId, userId).eq(Friend::getIsFriend, 1).eq(Friend::getIsBlack,0));
	}
}
