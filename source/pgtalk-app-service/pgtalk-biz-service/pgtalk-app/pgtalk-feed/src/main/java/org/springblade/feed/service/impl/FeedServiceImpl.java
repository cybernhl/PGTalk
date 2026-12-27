package org.springblade.feed.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.cache.friend.FriendCacheManger;
import org.springblade.common.model.MongoPage;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.feed.cache.FeedCacheManager;
import org.springblade.feed.config.LifeConfig;
import org.springblade.feed.model.dto.LifeSearchDTO;
import org.springblade.feed.model.vo.OfficialStarInfoVO;
import org.springblade.feed.sender.FanoutSender;
import org.springblade.feed.service.*;
import org.springblade.feed.utils.MessageFactory;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.feed.dto.FeedAddDTO;
import org.springblade.im.feed.dto.FeedUpdateDTO;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.entity.FeedFans;
import org.springblade.im.feed.vo.FeedCommentVO;
import org.springblade.im.feed.vo.FeedDetailVO;
import org.springblade.im.feed.vo.FeedPraiseVO;
import org.springblade.im.feed.vo.FeedVO;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.mapper.FeedMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.mongo.model.document.FeedDoc;
import org.springblade.mongo.model.document.FeedDocVo;
import org.springblade.mongo.model.document.FeedPraiseDoc;
import org.springblade.mongo.model.document.FeedUserDoc;
import org.springblade.mongo.model.utils.MongodbUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
@Slf4j
public class FeedServiceImpl extends ServiceImpl<FeedMapper, Feed> implements FeedService {

	@Autowired
	private IFriendClient friendService;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private MessageFactory messageFactory;

	@Autowired
	private FeedFansService feedFansService;

	@Autowired
	private FeedCommentService feedCommentService;

	@Autowired
	private FeedPraiseService feedPraiseService;

	@Autowired
	private FriendCacheManger friendCacheManger;

	@Autowired
	private LifeConfig lifeConfig;

	@Autowired
	private FanoutSender fanoutSender;

	@Autowired
	private FeedCacheManager feedCacheManager;

	@Autowired
	private IFeedBlackService feedBlackService;

	@Autowired
	private IOfficialStarService officialStarService;

	private final int BATCH_SIZE = 2000;

	@Override
	public MongoPage<FeedDocVo> getFeed(long userId, int pageNo) {
		MongoPage page = new MongoPage();
		page.setPageNo(pageNo);
		//好友列表（包含黑名单）
		Set<Long> friendIds = friendCacheManger.getFriendList(userId);
		//獲取用戶黑名單
		Set<Long> blackIds = friendService.getUserBlackList(userId, true).getData();
		//獲取追蹤用戶和推送通知的列表
		Set<Long> subscribeIds = feedFansService.getSubscribeUserIdList(userId);
		//好友列表+追踪列表 (不含黑名单)
		Set<Long> friendList = getFriendAndSubscribeList(friendIds, blackIds, subscribeIds);
		Criteria criteria = new Criteria();
		criteria.orOperator(Criteria.where("belongUserId")
			.is(userId).and("userId").nin(blackIds).and("status").is(1), Criteria.where("priv").is(4).and("status").is(1).and("belongUserId").in(friendList));
		Query query = Query.query(criteria);
		// 排序
		query.with(Sort.by(Sort.Direction.DESC, "createTime"));
		query.skip(page.getSkip()).limit(page.getPageSize());
		List<FeedDocVo> datas = mongoTemplate.find(query, FeedDocVo.class);
		for (FeedDocVo feedDocVo : datas) {
			// 10136194 == 10136358 ||
			if (feedDocVo.getUserId() == userId || friendIds.contains(feedDocVo.getUserId())) {
				feedDocVo.setSubscribeStatus(2); // 好友或自己
				log.debug("好友：{},Life用户: {},登录用户：{}", friendIds, feedDocVo.getUserId(), userId);
			} else if (subscribeIds.contains(feedDocVo.getUserId())) {
				feedDocVo.setSubscribeStatus(1); // 追踪
			}
			//處理朋友圈實體類的點贊總數那些
			processFeedDocVo(userId, feedDocVo);
		}
		page.setList(datas);
		return page;
	}


	@Override
	public FeedDoc getFeedByExt(String ext) {
		Criteria criteria = Criteria.where("ext").is(ext);
		Query query = Query.query(criteria);
		return mongoTemplate.findOne(query, FeedDoc.class);
	}

	/**
	 * 好友列表+追踪列表 (不含黑名单)
	 *
	 * @param friends     好友列表（包含黑名单）
	 * @param blackId     黑名单用户
	 * @param subscribeId 追踪用户
	 * @return 好友+追踪用户
	 */
	private Set<Long> getFriendAndSubscribeList(Set<Long> friends, Set<Long> blackId, Set<Long> subscribeId) {
		Set<Long> set = new HashSet<>();
		set.addAll(friends);
		set.addAll(subscribeId);
		if (blackId.size() > 0) {
			set.removeAll(blackId);
		}
		return set;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteFeed(long feedId, long userId) {
		Feed feed = this.lambdaQuery().eq(Feed::getUserId, userId).eq(Feed::getId, feedId).last("Limit 1").one();
		if (Func.isEmpty(feed)) {
			return;
		}
		feed.setStatus(-1);
		boolean update = this.updateById(feed);
		if (update) {
			Query query = Query.query(Criteria.where("feedId").is(feedId));
			mongoTemplate.updateMulti(query, Update.update("status", -1), FeedDocVo.class);
			Set<Long> userIdSet = Sets.newHashSet(friendService.getFriendIdList(userId).getData());
			if (feed.getPriv() == 4) {
				Set<Long> fansUserIdList = feedFansService.getFeedFansUserIdList(userId);
				userIdSet.addAll(fansUserIdList);
			}
			// 排除自己
			userIdSet.remove(userId);
			ImUser user = PGTalkUserCache.getImUser(userId);
			List<List<Long>> list = Lists.partition(new ArrayList<>(userIdSet), BATCH_SIZE);
			list.parallelStream().forEach(pageList -> {
				ImMessage message = messageFactory.deleteFeedNotice(user, userId, feedId, pageList);
				producerManger.sendForwardMsg(message, userId);
			});
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Feed addFeed(FeedAddDTO feedAddDTO) {
		ImUser user = PGTalkUserCache.getImUser(feedAddDTO.getUserId());
		if (Func.isEmpty(user)) {
			return null;
		}
		List<Long> idList = new ArrayList<>();
		List<Long> atList = new ArrayList<>();
		//可看用戶
		if (StringUtils.isNotBlank(feedAddDTO.getUids())) {
			String[] array = feedAddDTO.getUids().split(",");
			for (String s : array) {
				idList.add(Long.parseLong(s));
			}
		}
		//at用戶
		if (StringUtils.isNotBlank(feedAddDTO.getAt())) {
			String[] array = feedAddDTO.getAt().split(",");
			for (String s : array) {
				atList.add(Long.parseLong(s));
			}
		}
		// 部分可见
		if (feedAddDTO.getPriv() == 2) {
			for (Long userId : atList) {
				if (!idList.contains(userId)) {
					idList.add(userId);
				}
			}
			if (atList.size() > 0) {
				feedAddDTO.setUids(Func.join(idList));
			}
		}
		// 部分不可见
		if (feedAddDTO.getPriv() == 3) {
			atList.removeIf(idList::contains);
			if (atList.size() > 0) {
				feedAddDTO.setAt(Func.join(idList));
			}
		}
		String video = Func.toStr(feedAddDTO.getVideo(), "");
		String images = Func.toStr(feedAddDTO.getImages(), "");

		Feed imFeed = new Feed();
		imFeed.setCreateTime(System.currentTimeMillis());
		imFeed.setFeedImgs(images);
		imFeed.setFeedText(feedAddDTO.getText());
		imFeed.setStatus(1);
		imFeed.setFeedVideo(video);
		imFeed.setUserId(user.getId());
		imFeed.setUserName(user.getNickName());
		imFeed.setUserHeadUrl(user.getHeadUrl());
		imFeed.setLng(feedAddDTO.getLng());
		imFeed.setLat(feedAddDTO.getLat());
		imFeed.setAddress(feedAddDTO.getAddress());
		imFeed.setPriv(feedAddDTO.getPriv());
		imFeed.setAt(feedAddDTO.getAt());
		imFeed.setUids(feedAddDTO.getUids());
		imFeed.setExt(feedAddDTO.getExt());
		imFeed.setFeedThumbnail(feedAddDTO.getThumbnail());
		save(imFeed);

		FeedDoc feed = new FeedDoc();
		feed.setCreateTime(imFeed.getCreateTime());
		feed.setFeedImgs(imFeed.getFeedImgs());
		feed.setFeedText(imFeed.getFeedText());
		feed.setStatus(imFeed.getStatus());
		feed.setUserName(imFeed.getUserName());
		feed.setUserHeadUrl(imFeed.getUserHeadUrl());
		feed.setUserId(imFeed.getUserId());
		feed.setFeedId(imFeed.getId());
		feed.setFeedVideo(imFeed.getFeedVideo());
		feed.setLng(feedAddDTO.getLng());
		feed.setLat(feedAddDTO.getLat());
		feed.setAddress(feedAddDTO.getAddress());
		feed.setPriv(feedAddDTO.getPriv());
		feed.setAt(feedAddDTO.getAt());
		feed.setUids(feedAddDTO.getUids());
		feed.setExt(feedAddDTO.getExt());
		feed.setIsOfficialStar(Func.isEmpty(user.getIsOfficialStar()) ? 0 : user.getIsOfficialStar());
		feed.setFeedThumbnail(feedAddDTO.getThumbnail());
		// 保存给自己
		feed.setBelongUserId(user.getId());
		mongoTemplate.save(feed);
		// 保存给好友
		List<Friend> friends = friendService.getFriends(user.getId()).getData();
		Set<Long> excepts = friendService.getUserBlackList(user.getId(), false).getData();
		List<Long> sendFriendList = new ArrayList<>();
		//查詢出好友是否開啓推送通知
		Set<Long> fans = feedFansService.getFeedFansUserIdList(feedAddDTO.getUserId());
		for (Friend friend : friends) {
			if (excepts.contains(friend.getFriendId())) {
				continue;
			}
			//可看
			Boolean flag = isAppend(friend.getFriendId(), feedAddDTO.getUids(), feedAddDTO.getPriv());
			//部分可看
			Boolean bool = isAppend(friend.getFriendId(), feedAddDTO.getAt(), 2);
			if (flag) {
				if (feedAddDTO.getPriv() != 4) {
					feed.setId(null);
					feed.setBelongUserId(friend.getFriendId());
					mongoTemplate.save(feed);
				}
				//查看好友是否開啓推送通知
				if (fans.contains(friend.getFriendId())){
					//给好友推送消息
					log.info("好友ID：{}好友開啓了推送通知",friend.getFriendId());
					sendFriendList.add(friend.getFriendId());
				}
			}
			if (flag && bool) {
				// 保存提醒人的用户信息
				ImUser fuser = PGTalkUserCache.getImUser(friend.getFriendId());
				if (Func.isEmpty(fuser)) {
					continue;
				}
				FeedUserDoc atUser = new FeedUserDoc();
				atUser.setUserName(org.apache.commons.lang.StringUtils.isBlank(friend.getRemark()) ? fuser.getNickName() : friend.getRemark());
				atUser.setUserHeadUrl(fuser.getHeadUrl());
				atUser.setUserId(fuser.getId());
				atUser.setFeedId(imFeed.getId());
				mongoTemplate.save(atUser);
				Update update = new Update();
				List<Long> in = new ArrayList<>();
				in.add(fuser.getId());
				in.add(user.getId());
				mongoTemplate.updateMulti(
					Query.query(Criteria.where("feedId").is(imFeed.getId()).and("belongUserId")
						.in(in)),
					update.push("atUsers", atUser), FeedDoc.class);

				//给好友推送@消息
				ImMessage message = messageFactory.remindFeedNotice(imFeed, friend.getFriendId(), user);
				producerManger.sendForwardAndStoreMsg(message, friend.getFriendId());

			}
		}
		if (sendFriendList.size() > 0) {
			ImMessage message = messageFactory.newFeedNotice(imFeed, 0L, user, sendFriendList);
			producerManger.sendForwardMsg(message, 0L);
		}
		if (feedAddDTO.getPriv() == 4) {
			Set<Long> friendIds = friends.stream().map(Friend::getFriendId).collect(Collectors.toSet());
			// 粉丝用户
			Set<Long> fansUserIdList = feedFansService.getFeedFansUserIdList(user.getId());
			fansUserIdList.removeAll(friendIds);
			List<Long> userIdList = new ArrayList<>(fansUserIdList);
			List<List<Long>> list = Lists.partition(userIdList, BATCH_SIZE);
			list.parallelStream().forEach(pageList -> {
				ImMessage message = messageFactory.newFeedNotice(imFeed, user.getId(), user, pageList);
				producerManger.sendForwardMsg(message, user.getId());
			});
			if (feedAddDTO.getReward()) {
				// TalkMoney活動
				fanoutSender.sendPostFeedMsg(imFeed);
			}
		}
		return imFeed;
	}

	@Override
	public FeedDocVo getOneFeed(long feedId, long userId) {
		Criteria criteria = new Criteria();
		criteria.orOperator(Criteria.where("feedId").is(feedId).and("belongUserId").is(userId),
			Criteria.where("priv").is(4).and("feedId").is(feedId));
		Query q = Query.query(criteria);
		FeedDocVo feedDocVo = mongoTemplate.findOne(q, FeedDocVo.class);
		processFeedDocVo(userId, feedDocVo);
		return feedDocVo;
	}

	@Override
	public FeedDetailVO getFeedDetail(long feedId, long userId, long friendId) {
		Feed feed = this.lambdaQuery().eq(Feed::getId, feedId).eq(Feed::getStatus, 1).one();
		if (feed == null) {
			return null;
		}
		FeedDetailVO feedVo = new FeedDetailVO();
		BeanUtils.copyProperties(feed, feedVo);
		Set<String> friendIds = new HashSet<>();
		boolean isPublic = feed.getPriv() == 4;
		if (!isPublic) {
			friendIds = friendService.getMixFriend(userId, friendId, 0).getData();
			friendIds.add(String.valueOf(userId));
			friendIds.add(String.valueOf(friendId));
		}
		feedVo.setFeedId(feedId);
		List<FeedCommentVO> feedCommentList = feedCommentService.getFeedCommentList(friendIds, feedId, isPublic);
		feedVo.setImFeedComments(feedCommentList);

		List<FeedPraiseVO> feedPraiseList = feedPraiseService.getFeedPraiseList(friendIds, feedId, isPublic);
		feedVo.setImFeedPraises(feedPraiseList);
		feedVo.setCommentTotal(feedCommentList.size());
		processFeedDetailVO(feedVo, feedPraiseList, userId);

		if (feedVo.getUserId() == userId) {
			feedVo.setSubscribeStatus(2);
		} else {
			Set<Long> friends = friendCacheManger.getFriendList(feedVo.getUserId());
			if (friends.contains(userId)) {
				feedVo.setSubscribeStatus(2);
			} else {
				boolean subscribe = feedFansService.isSubscribe(feedVo.getUserId(), userId);
				feedVo.setSubscribeStatus(subscribe ? 1 : 0);
			}
		}
		feedCacheManager.updateLifeViewer(feedId, lifeConfig.getLiveReadExpiredTime().getSeconds());
		return feedVo;
	}

	private void processFeedDetailVO(FeedDetailVO feedVo, List<FeedPraiseVO> feedPraiseList, long userId) {
		feedVo.setPraiseTotal(feedPraiseList.size());
		boolean isPraise = feedPraiseList.parallelStream().anyMatch(item -> Objects.equals(userId, item.getUserId()));
		feedVo.setIsPraise(isPraise ? 1 : 0);
	}

	@Override
	public FeedDocVo getOneFeedVo(long feedId, long userId) {
		Criteria criteria = new Criteria();
		criteria.orOperator(Criteria.where("feedId").is(feedId).and("belongUserId").is(userId).and("status").is(1),
			Criteria.where("priv").is(4).and("feedId").is(feedId).and("status").is(1));
		Query q = Query.query(criteria);
		FeedDocVo feedDocVo = mongoTemplate.findOne(q, FeedDocVo.class);
		if (feedDocVo == null) {
			return null;
		}
		if (feedDocVo.getUserId() == userId) {
			feedDocVo.setSubscribeStatus(2);
		} else {
			Set<Long> friends = friendCacheManger.getFriendList(feedDocVo.getUserId());
			if (friends.contains(userId)) {
				feedDocVo.setSubscribeStatus(2);
			} else {
				boolean subscribe = feedFansService.isSubscribe(feedDocVo.getUserId(), userId);
				feedDocVo.setSubscribeStatus(subscribe ? 1 : 0);
			}
		}
		processFeedDocVo(userId, feedDocVo);
		feedCacheManager.updateLifeViewer(feedId, lifeConfig.getLiveReadExpiredTime().getSeconds());
		return feedDocVo;
	}

	/**
	 * 用户修改资料时候更新朋友圈保存的用户数据
	 * 包括 评论点赞 还有@
	 *
	 * @param userId
	 */
	@Override
	public void updateFeed(long userId, String userName, String headUrl) {
		Query query = Query.query(Criteria.where("userId").is(userId));
		if (!StringUtils.isBlank(userName)) {
			this.update(Wrappers.<Feed>lambdaUpdate().set(Feed::getUserName, userName).eq(Feed::getUserId, userId));
			mongoTemplate.updateMulti(query, Update.update("userName", userName), FeedDoc.class);
		}
		if (!StringUtils.isBlank(headUrl)) {
			this.update(Wrappers.<Feed>lambdaUpdate().set(Feed::getUserHeadUrl, headUrl).eq(Feed::getUserId, userId));
			mongoTemplate.updateMulti(query, Update.update("userHeadUrl", headUrl), FeedDoc.class);
		}
	}


	private Boolean isAppend(long userId, String uids, int priv) {
		String[] users = {};
		if (!org.apache.commons.lang.StringUtils.isBlank(uids)) {
			users = uids.split(",");
		}
		ArrayList<Long> list = new ArrayList<>();
		for (int i = 0; i < users.length; i++) {
			list.add(Long.parseLong(users[i]));
		}
		// 0 公开全返 true 1 私人 全返false  2 部分人可看 在uid[] 的为true 3 部分人不可看 在uid[]的为false
		Boolean flag = false;
		switch (priv) {
			case 0:
			case 4:
				flag = true;
				break;
			case 1:
				flag = false;
				break;
			case 2:
				flag = list.contains(userId);
				break;
			case 3:
				flag = !list.contains(userId);
				break;
			default:
				break;
		}
		return flag;
	}

	@Override
	public void deleteFriendFeed(long userId, long destId) {
		Query q = Query.query(Criteria.where("belongUserId").is(userId).and("userId").is(destId));
		mongoTemplate.updateMulti(q, Update.update("status", -1), FeedDoc.class);

		q = Query.query(Criteria.where("belongUserId").is(destId).and("userId").is(userId));
		mongoTemplate.updateMulti(q, Update.update("status", -1), FeedDoc.class);
	}

	@Override
	public MongoPage getMyFeed(long userId, MongoPage page) {
		Query query = Query.query(Criteria.where("belongUserId").is(userId).and("userId").is(userId).and("status").is(1));
		// 排序
		query.skip(page.getSkip()).limit(page.getPageSize());
		query.with(Sort.by(Sort.Direction.DESC, "createTime"));
		List<FeedDocVo> datas = mongoTemplate.find(query, FeedDocVo.class);
		for (FeedDocVo feedDocVo : datas) {
			// 處理Life數據
			processFeedDocVo(userId, feedDocVo);
		}
		page.setList(datas);
		return page;
	}

	/**
	 * 處理Life
	 *
	 * @param userId
	 * @param feedDocVo
	 */
	private void processFeedDocVo(long userId, FeedDocVo feedDocVo) {
		List<FeedPraiseDoc> imFeedPraises = feedDocVo.getImFeedPraises();
		feedDocVo.setPraiseTotal(imFeedPraises.size());
		feedDocVo.setCommentTotal(feedDocVo.getImFeedComments().size());
		boolean isPraise = imFeedPraises.parallelStream().anyMatch(item -> userId == item.getUserId());
		feedDocVo.setIsPraise(isPraise ? 1 : 0);
	}

	@Override
	public MongoPage getUserFeed(long userId, long destId, MongoPage page) {
		Criteria criteria = new Criteria();
		criteria.orOperator(Criteria.where("belongUserId").is(userId).and("userId").is(destId).and("status").is(1), Criteria.where("belongUserId").is(destId).and("priv").is(4).and("status").is(1));
		Query query = Query.query(criteria);
		// 排序
		query.skip(page.getSkip()).limit(page.getPageSize());
		query.with(Sort.by(Sort.Direction.DESC, "createTime"));
		List<FeedDocVo> datas = mongoTemplate.find(query, FeedDocVo.class);
		for (FeedDocVo feedDocVo : datas) {
			processFeedDocVo(userId, feedDocVo);
		}
		page.setList(datas);
		return page;
	}

	@Override
	public PgPage<FeedDetailVO> getFriendFeed(long userId, long friendId, int pageNo) {
		IPage<FeedDetailVO> feedPage = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>();
		feedPage.setCurrent(pageNo);
		feedPage.setSize(20);
		List<FeedDetailVO> feed = new ArrayList<>();
		boolean isFriend = friendService.isFriend(userId, friendId).getData();
		if (!isFriend) {
			// 當前用戶已拉黑
			boolean black = feedBlackService.isBlack(userId, friendId);
			if (black) {
				return PgPage.of(feedPage);
			}
			feed = baseMapper.getPublicFeed(feedPage, userId, friendId);
		} else {
			Set<Long> blackIds = friendService.getUserBlackList(userId, true).getData();
			if (!blackIds.contains(friendId)) {
				feed = baseMapper.getFriendFeed(feedPage, userId, friendId);
			}
		}
		feedPage.setRecords(feed);
		List<FeedDetailVO> list = feedPage.getRecords();
		Set<String> friends = friendService.getMixFriend(userId, friendId, 0).getData();
		friends.add(String.valueOf(userId));
		friends.add(String.valueOf(friendId));
		for (FeedDetailVO feedVo : list) {
			List<FeedCommentVO> feedCommentList = feedCommentService.getFeedCommentList(friends, feedVo.getId(), feedVo.getPriv() == 4);
			feedVo.setImFeedComments(feedCommentList);
			feedVo.setCommentTotal(feedCommentList.size());
			if (feedVo.getUserId() == userId) {
				feedVo.setSubscribeStatus(2);
			} else {
				Set<Long> friendList = friendCacheManger.getFriendList(feedVo.getUserId());
				if (friendList.contains(userId)) {
					feedVo.setSubscribeStatus(2);
				} else {
					boolean subscribe = feedFansService.isSubscribe(feedVo.getUserId(), userId);
					feedVo.setSubscribeStatus(subscribe ? 1 : 0);
				}
			}
			List<FeedPraiseVO> feedPraiseList = feedPraiseService.getFeedPraiseList(friends, feedVo.getId(), feedVo.getPriv() == 4);
			feedVo.setImFeedPraises(feedPraiseList);
			processFeedDetailVO(feedVo, feedPraiseList, userId);
		}
		return PgPage.of(feedPage);
	}

	@Override
	public MongoPage searchFeed(long userId, long year, int month, int pageNo) {
		MongoPage page = new MongoPage();
		page.setPageNo(pageNo);
		//获取当前月第一天：
		Calendar c = Calendar.getInstance();
		c.set(Calendar.YEAR, Integer.parseInt(String.valueOf(year)));
		c.set(Calendar.MONTH, month - 1);
		c.set(Calendar.DAY_OF_MONTH, 1);
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		String date = formatter.format(c.getTime());
		String string = date + " 00:00:00";
		SimpleDateFormat beginFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Long beginTime = (long) 0;
		Long endTime = (long) 0;
		try {
			beginTime = beginFormat.parse(string).getTime();
			c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
			date = formatter.format(c.getTime());
			string = date + " 00:00:00";
			endTime = beginFormat.parse(string).getTime() + 864000;
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Set<Long> blackid = friendService.getUserBlackList(userId, false).getData();
		Query query = Query.query(Criteria.where("belongUserId").is(userId).and("userId").nin(blackid).and("createTime").gte(beginTime).lt(endTime).and("status").is(1));
		// 排序
		query.with(Sort.by(Sort.Direction.DESC, "createTime"));
		query.skip(page.getSkip()).limit(page.getPageSize());

		List<FeedDoc> datas = mongoTemplate.find(query, FeedDoc.class);
		page.setList(datas);
		return page;
	}

	/**
	 * 用户设置朋友圈权限
	 *
	 * @param userId
	 * @param friendId
	 * @param priv     0 关闭权限 1 开启权限
	 * @param direct   0 设置我的朋友圈不给好友看权限  1 设置不看好友的朋友圈权限
	 * @return 设置不给好友看时候直接删除好友动态内我的朋友圈
	 * 设置不看好友的 在我的朋友圈 删除好友动态
	 */
	@Override
	public boolean setFeedAuth(long userId, long friendId, int priv, int direct) {
		boolean success;
		if (direct == 0) {
			success = friendService.updateFriendUserFeedPrivate(priv, userId, friendId).getData();
		} else {
			success = friendService.updateFriendFeedPrivate(priv, userId, friendId).getData();
		}
		if (success) {
			if (priv == 0) {
				Query q = new Query();
				if (direct == 0) {
					q = Query.query(Criteria.where("belongUserId").is(friendId).and("userId").is(userId));
				} else {
					q = Query.query(Criteria.where("belongUserId").is(userId).and("userId").is(friendId));
				}
				mongoTemplate.updateMulti(q, Update.update("status", -1), FeedDoc.class);
			}
		}
		return success;
	}

	@Override
	public Map<String, Object> getFeedAlbum(long userId) {
		return baseMapper.getFeedAlbum(userId);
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
		Map<String, Object> map = baseMapper.selectFeedAuth(userId, friendId);
		HashMap<String, Object> result = new HashMap<>();
		if (map == null) {
			result.put("feedPrivUser", "0");
			result.put("feedPrivFriend", "0");
			result.put("isBlack", "0");
			result.put("remark", "");
			result.put("snapchat", "0");
			result.put("screen", "0");
			result.put("fscreen", "0");
			return result;
		}
		JSONObject json = JSON.parseObject(JSON.toJSONString(map, SerializerFeature.WriteNullStringAsEmpty));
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
	public MongoPage<FeedDocVo> photoWall(int pageNo, Long userId, Long feedId, String version, Integer lifeSort) {
		MongoPage page = new MongoPage();
		// 版本號為空 朋友圈照片墻模式 由於feedId變動 頁碼不更新
		// 版本號不為空 朋友圈滑動瀏覽 由於feedId固定 頁碼更新
		if (Func.isNotBlank(version)) {
			page.setPageNo(pageNo);
		}
		Criteria criteria = new Criteria();
		//life分類
		switch (lifeSort) {
			case 0:
				criteria.orOperator(
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedImgs").ne(null), Criteria.where("feedImgs").ne("")),
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedVideo").ne(null), Criteria.where("feedVideo").ne("")));
				break;
			case 1:
				criteria.orOperator(
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedVideo").ne(null), Criteria.where("feedVideo").ne("")));
				break;
			case 2:
				criteria.andOperator(
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedImgs").ne(null), Criteria.where("feedImgs").ne("")))
					.and("feedVideo").is(null).and("feedVideo").is("");
				break;
		}

		List<Long> feedBlackList = feedBlackService.getFeedBlackList(userId, 0);
		if (Func.isNotEmpty(feedId) && feedId > 0) {
			if (Func.isNotBlank(version)) {
				criteria.andOperator(Criteria.where("feedId").lte(feedId), Criteria.where("feedId").nin(feedBlackList));
			} else {
				if (lifeSort == 1) {
					criteria.andOperator(Criteria.where("feedId").lte(feedId), Criteria.where("feedId").nin(feedBlackList));
				} else {
					criteria.andOperator(Criteria.where("feedId").lt(feedId), Criteria.where("feedId").nin(feedBlackList));
				}
			}
		} else {
			criteria.and("feedId").nin(feedBlackList);
		}
		List<Long> userBlackList = feedBlackService.getFeedBlackList(userId, 1);
		if (userBlackList.size() > 0) {
			criteria.and("userId").nin(userBlackList);
		}
		Query query = Query.query(criteria);
		// 排序
		query.with(Sort.by(Sort.Direction.DESC, "createTime"));
		query.skip(page.getSkip()).limit(page.getPageSize());
		List<FeedDocVo> datas = mongoTemplate.find(query, FeedDocVo.class);
		Set<Long> friendIds = friendCacheManger.getFriendList(userId);
		Set<Long> subscribeIds = feedFansService.getSubscribeUserIdList(userId);
		for (FeedDocVo feedDocVo : datas) {
			// 10136194 == 10136358 ||
			if (feedDocVo.getUserId() == userId || friendIds.contains(feedDocVo.getUserId())) {
				feedDocVo.setSubscribeStatus(2); // 好友或自己
				log.debug("好友：{},Life用户: {},登录用户：{}", friendIds, feedDocVo.getUserId(), userId);
			} else if (subscribeIds.contains(feedDocVo.getUserId())) {
				feedDocVo.setSubscribeStatus(1); // 追踪
			}
			processFeedDocVo(userId, feedDocVo);
			feedDocVo.setImFeedPraises(new ArrayList<>());
			feedDocVo.setImFeedComments(new ArrayList<>());
		}
		page.setList(datas);
		return page;
	}


	@Override
	public MongoPage<FeedDocVo> lifeFeedSearch(Long userId, LifeSearchDTO dto) {
		MongoPage page = new MongoPage();
		page.setPageNo(dto.getPageNo());
		page.setPageSize(dto.getPageSize());
		Criteria criteria = Criteria.where("priv").is(4).and("status").is(1);
		if (StringUtils.isNotBlank(dto.getKeyword())) {
			String regex = ".*?" + MongodbUtil.escapeExprSpecialWord(dto.getKeyword()) + ".*";
			criteria.and("feedText").regex(regex, "i");
		}
		Query query = Query.query(criteria);
//        log.info("Life动态搜索条件===={}", JSON.toJSONString(query.getQueryObject()));
		// 排序
		query.with(Sort.by(Sort.Direction.DESC, "createTime"));
		query.skip(page.getSkip()).limit(page.getPageSize());
		List<FeedDocVo> list = mongoTemplate.find(query, FeedDocVo.class);
		Set<Long> friendIds = friendCacheManger.getFriendList(userId);
		Set<Long> subscribeIds = feedFansService.getSubscribeUserIdList(userId);
		for (FeedDocVo feedDocVo : list) {
			if (feedDocVo.getUserId().equals(userId) || friendIds.contains(feedDocVo.getUserId())) {
				// 好友或自己
				feedDocVo.setSubscribeStatus(2);
				log.debug("好友：{},Life用户: {},登录用户：{}", friendIds, feedDocVo.getUserId(), userId);
			} else if (subscribeIds.contains(feedDocVo.getUserId())) {
				// 追踪
				feedDocVo.setSubscribeStatus(1);
			}
		}
		page.setList(list);
		return page;
	}

	@Override
	public Map<String, Object> getFeedCollect(long feedUserId, long fansUserId) {
		Map<String, Object> result = Maps.newHashMap();
//        result.put("commentNum", feedCommentService.statisticsCommentNum(feedUserId));
		result.put("friendNum",friendService.statisticsFriendNum(feedUserId).getData());
		result.put("followNum", feedFansService.statisticsFollowNum(feedUserId));
		result.put("praiseNum", feedPraiseService.statisticsPraiseNum(feedUserId));
		result.put("fansNum", feedFansService.statisticsFansNum(feedUserId));
		FeedFans feedFans = feedFansService.getFeedFans(feedUserId, fansUserId);
		if (feedUserId == fansUserId || feedFans == null){
			result.put("isSubscribe",0);
		}else {
			result.put("isSubscribe", feedFans.getIsSubscribe());
		}
		return result;
	}


	@Override
	public MongoPage<FeedDocVo> lifeFeedRandom(Long userId, Integer pageNo, Integer lifeSort) {
		List<AggregationOperation> operations = new ArrayList<>();
		int pageSize = 20;

		Integer lifePeriod = lifeConfig.getLifePeriod();

		// 时间范围
		Long beginTime = DateUtils.minusDays(DateUtils.now(), lifePeriod).getTime();
		Long endTime = System.currentTimeMillis();

		// 过滤公开动态以及时间范围
		Criteria baseCriteria = Criteria.where("priv").is(4).and("status").is(1).and("createTime").gte(beginTime).lt(endTime);
		operations.add(Aggregation.match(baseCriteria));

		// 过滤图片跟视频
		Criteria imgAndVideo = new Criteria();
		//life分類
		switch (lifeSort) {
			case 0:
				imgAndVideo.orOperator(
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedImgs").ne(null), Criteria.where("feedImgs").ne("")),
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedVideo").ne(null), Criteria.where("feedVideo").ne("")));
				break;
			case 1:
				imgAndVideo.orOperator(
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedVideo").ne(null), Criteria.where("feedVideo").ne("")));
				break;
			case 2:
				imgAndVideo.orOperator(
					Criteria.where("priv").is(4).and("status").is(1).andOperator(Criteria.where("feedImgs").ne(null), Criteria.where("feedImgs").ne("")));
				break;
		}
		operations.add(Aggregation.match(imgAndVideo));

		// 过滤已读的朋友圈
		Set<Long> lifeRandom = feedCacheManager.getLifeRandom(userId);
		if (lifeRandom.size() > 0) {
			Criteria feedId = Criteria.where("feedId").nin(lifeRandom);
			operations.add(Aggregation.match(feedId));
		}
		operations.add(Aggregation.sample(pageSize));
		//聚合
		Aggregation aggregation = Aggregation.newAggregation(operations);
		AggregationResults<FeedDoc> aggregate = mongoTemplate.aggregate(aggregation, FeedDoc.class, FeedDoc.class);
		List<FeedDoc> list = aggregate.getMappedResults();
		int size = list.size();
		if (size > 0) {
			Set<Long> feedIds = list.stream().map(FeedDoc::getFeedId).collect(Collectors.toSet());
			feedIds.addAll(lifeRandom);
			feedCacheManager.setLifeRandom(userId, feedIds);
		}
		if (size == 0 || size < pageSize) {
			feedCacheManager.deleteLifeRandom(userId);
		}
		MongoPage page = new MongoPage();
		page.setPageNo(1);
		page.setPageSize(pageSize);
		page.setList(list);
		return page;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteUserFeed(Long userId) {
		Query query = Query.query(Criteria.where("userId").is(userId));
		mongoTemplate.updateMulti(query, Update.update("status", -1), FeedDocVo.class);

		Query q = Query.query(Criteria.where("belongUserId").is(userId));
		mongoTemplate.updateMulti(q, Update.update("status", -1), FeedDoc.class);

		this.update(Wrappers.<Feed>lambdaUpdate().eq(Feed::getUserId, userId).set(Feed::getStatus, -1));
	}

	@Override
	public Feed getDbFeed(Long userId, Long feeId) {
		Feed feed = this.lambdaQuery().eq(Feed::getUserId, userId).eq(Feed::getId, feeId).one();
		return feed;
	}

	/**
	 * 修改life發文
	 *
	 * @param userId
	 */
	@Override
	public Feed updateFeed(Long userId, FeedUpdateDTO feedUpdateDTO) {
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (Func.isEmpty(user)) {
			return null;
		}
		//查詢數據庫中的life
		Feed feed = getDbFeed(userId, feedUpdateDTO.getFeedId());
		if (feed == null) {
			return null;
		}
		//修改文字
		feed.setFeedText(feedUpdateDTO.getFeedText());
		feed.setExt(feedUpdateDTO.getExt());
		//修改照片
		String images = Func.toStr(feedUpdateDTO.getFeedImgs(), "");
		feed.setFeedImgs(images);
		//地理位置修改
		if (feed.getAddress().isEmpty()) {
			feed.setAddress(feedUpdateDTO.getAddress());
		}
		//新的at
		Set<Long> set = new HashSet<>(Func.toLongList(feed.getAt()));
		Set<Long> set1 = new HashSet<>(Func.toLongList(feedUpdateDTO.getAt()));
		set1.removeAll(set);

		feed.setFeedThumbnail(feedUpdateDTO.getThumbnail());
		feed.setAt(feedUpdateDTO.getAt());
		feed.setLng(feedUpdateDTO.getLng());
		feed.setLat(feedUpdateDTO.getLat());
		feed.setFeedVideo(feedUpdateDTO.getFeedVideo());
		feed.setUpdateTime(System.currentTimeMillis());
		this.saveOrUpdate(feed);

		//將數據庫中數據保存到mongodb
		Query query = Query.query(Criteria.where("userId").is(userId).and("feedId").is(feedUpdateDTO.getFeedId()));
		Update update = new Update();
		update.set("feedImgs", feedUpdateDTO.getFeedImgs());
		update.set("feedText", feedUpdateDTO.getFeedText());
		update.set("lat", feedUpdateDTO.getLat());
		update.set("lng", feedUpdateDTO.getLng());
		update.set("address", feedUpdateDTO.getAddress());
		update.set("at", feedUpdateDTO.getAt());
		update.set("feedVideo", feedUpdateDTO.getFeedVideo());
		update.set("ext", feedUpdateDTO.getExt());
		update.set("feedThumbnail", feedUpdateDTO.getThumbnail());
		mongoTemplate.updateMulti(query, update, FeedDoc.class);

		//保存好友查看
		//獲取好友
		List<Friend> friends = friendService.getFriends(userId).getData();
		//獲取黑名單
		Set<Long> userBlackList = friendService.getUserBlackList(userId, false).getData();
		//查詢出好友是否開啓推送通知
		Set<Long> fans = feedFansService.getFeedFansUserIdList(userId);
		List<Long> list = new ArrayList<>();
		for (Friend friend : friends) {
			if (userBlackList.contains(friend.getFriendId())) {
				continue;
			}
			//可看用戶
			Boolean flag = isAppend(friend.getFriendId(), feed.getUids(), feed.getPriv());
			//部分可看
			Boolean bool = isAppend(friend.getFriendId(), feed.getAt(), 2);
			if (flag) {
				if (fans.contains(friend.getFriendId())){
					// 發送好友消息
					list.add(friend.getFriendId());
				}
			}
			if (flag && bool) {
				//保存提醒人的用户信息
				ImUser fuser = PGTalkUserCache.getImUser(friend.getFriendId());
				if (Func.isEmpty(fuser)) {
					continue;
				}
				if (set1.size() > 0) {
					if (set1.contains(friend.getFriendId())) {
						//儅新增at聯係人時候，插入新的聯係人
						ImUser friendUser = PGTalkUserCache.getImUser(friend.getFriendId());
						//朋友圈提醒用戶
						FeedUserDoc atUser = new FeedUserDoc();
						atUser.setUserName(org.apache.commons.lang.StringUtils.isBlank(friend.getRemark()) ? friendUser.getNickName() : friend.getRemark());
						atUser.setUserHeadUrl(friendUser.getHeadUrl());
						atUser.setUserId(friend.getFriendId());
						atUser.setFeedId(feedUpdateDTO.getFeedId());
						mongoTemplate.save(atUser);
						List<Long> in = new ArrayList<>();
						in.add(friend.getFriendId());
						in.add(user.getId());
						mongoTemplate.updateMulti(Query.query(Criteria.where("feedId").is(feed.getId()).and("belongUserId").in(in)), update.push("atUsers", atUser), FeedDoc.class);
					}
				}
				//給好友推送@消息
				ImMessage message = messageFactory.remindFeedNotice(feed, friend.getFriendId(), user);
				producerManger.sendForwardAndStoreMsg(message, friend.getFriendId());
			}
		}

		if (list.size() > 0) {
			ImMessage message = messageFactory.newFeedNotice(feed, 0L, user, list);
			producerManger.sendForwardMsg(message, 0L);
		}
		if (feed.getPriv() == 4) {
			// 粉丝用户
			Set<Long> friendIds = friends.stream().map(Friend::getFriendId).collect(Collectors.toSet());
			Set<Long> fansUserIdList = feedFansService.getFeedFansUserIdList(user.getId());
			fansUserIdList.removeAll(friendIds);
			List<Long> userIdList = new ArrayList<>(fansUserIdList);
			List<Long> pageList;
			for (int from = 0, to = 0, size = userIdList.size(); from < size; from = to) {
				to = Math.min(from + BATCH_SIZE, size);
				pageList = userIdList.subList(from, to);
				// 进行分批处理 pageList,给追踪粉丝推送消息
				ImMessage message = messageFactory.newFeedNotice(feed, 0L, user, pageList);
				producerManger.sendForwardMsg(message, 0L);
			}
		}
		return feed;
	}

	@Override
	public List<FeedVO> getNewSixHotLifeList(long userId) {
		int pageSize = 20;
		Integer lifePeriod = lifeConfig.getLifePeriod();
		Long beginTime = DateUtils.minusDays(DateUtils.now(), lifePeriod).getTime();
		Long endTime = System.currentTimeMillis();
		List<FeedVO> feedVOList = baseMapper.selectNotContainBlacklist(userId, beginTime, endTime, pageSize);
		List<FeedVO> resultList = new ArrayList<>();
		for (FeedVO feedVO : feedVOList) {
			Double score = feedCacheManager.getScore(feedVO.getId());
			if (Func.isEmpty(score)) {
				score = 0D;
			}
			int nowScore = feedVO.getPraiseTotal() + (int) Math.ceil(score * 0.5);
			feedVO.setLifeViewsTotal(score.intValue());
			feedVO.setLifePostFactor(nowScore);
			resultList.add(feedVO);
		}
		//求点赞数以及浏览数总和排名最高的前6条数据。
		return resultList.stream().sorted(Comparator.comparing(FeedVO::getLifePostFactor).reversed()).limit(6).collect(Collectors.toList());
	}

	@Override
	@RedisLock(value = "UpdateShareNumberLock:", param = "#userId")
	public boolean updateShareNumber(Long userId, Long feedId, Integer count) {
		boolean update = this.update(Wrappers.lambdaUpdate(Feed.class).eq(Feed::getId, feedId).setSql("share_count = share_count + " + count));
		if (update) {
			mongoTemplate.updateMulti(Query.query(Criteria.where("feedId").is(feedId)), new Update().inc("shareCount", count), FeedDocVo.class);
		}
		return update;
	}
}
