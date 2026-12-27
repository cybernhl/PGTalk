package org.springblade.feed.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.feed.service.FeedPraiseService;
import org.springblade.feed.service.FeedService;
import org.springblade.feed.utils.MessageFactory;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.entity.FeedPraise;
import org.springblade.im.feed.vo.FeedPraiseVO;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.mapper.FeedPraiseMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.mongo.model.document.FeedDoc;
import org.springblade.mongo.model.document.FeedPraiseDoc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Slf4j
@Service
public class FeedPraiseServiceImpl extends ServiceImpl<FeedPraiseMapper, FeedPraise> implements FeedPraiseService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private FeedService feedService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private MessageFactory messageFactory;

    @Autowired
    private IFriendClient friendService;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Override
    public FeedPraise getFeedPraise(long feedId,Long userId) {
		return this.lambdaQuery().eq(FeedPraise::getFeedId, feedId).eq(FeedPraise::getUserId, userId).one();
    }

    public boolean deleteFeedPraise (long feedId,Long userId) {
		return this.remove(Wrappers.<FeedPraise>lambdaQuery().eq(FeedPraise::getUserId, userId).eq(FeedPraise::getFeedId, feedId));
    }

    @Override
	@RedisLock(value = "AddFeedPraiseLock:", param = "#loginUserId")
    public Result addFeedPraise(long feedId, Long loginUserId) {
		try {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			Feed dbFeed = feedService.getById(feedId);
			if (Func.isEmpty(dbFeed) || dbFeed.getStatus() == -1) {
				return Result.createFail(TipConstant.FEED_IS_DEL);
			}
			if (dbFeed.getPriv() != 4) {
				Set<Long> expcets = friendService.getUserBlackList(dbFeed.getUserId(), false).getData();
				//  三方有一方设置了权限或者
				if (expcets.contains(user.getId())) {
					return Result.createFail(TipConstant.FEED_CANNOT_PRAISE);
				}
			}
			FeedPraise feedPraise = getFeedPraise(feedId,user.getId());
			if (Objects.nonNull(feedPraise)) {
				return Result.createSuccessData(feedService.getOneFeed(feedId, loginUserId));
			}

			FeedPraise dbPraise = new FeedPraise();
			dbPraise.setCreateTime(System.currentTimeMillis());
			dbPraise.setFeedId(feedId);
			dbPraise.setUserId(user.getId());
			dbPraise.setUserName(user.getName());
			dbPraise.setUserHeadUrl(user.getHeadUrl());
			save(dbPraise);

			FeedPraiseDoc praise = new FeedPraiseDoc();
			praise.setCreateTime(dbPraise.getCreateTime());
			praise.setId(dbPraise.getId());
			praise.setUserId(dbPraise.getUserId());
			praise.setUserName(dbPraise.getUserName());
			praise.setUserHeadUrl(dbPraise.getUserHeadUrl());
			praise.setFeedId(dbFeed.getId());
			mongoTemplate.save(praise);

			long feedCreatorId = dbFeed.getUserId();
			Set<Long> list = new HashSet<>();
			list.add(user.getId());
			list.add(feedCreatorId);

			Update update = new Update();
			update.push("imFeedPraises", praise);
			mongoTemplate.updateMulti(
				Query.query(Criteria.where("feedId").is(feedId).and("belongUserId").in(list)),
				update, FeedDoc.class);

			asyncTaskExecutor.execute(() -> {
				// zan我的朋友的动态,推送给我与好友交集的好友。
				Set<String> ids = friendService.getMixFriend(feedCreatorId, user.getId(), 0).getData();
				Set<Long> userIds = ids.stream().map(Func::toLong).collect(Collectors.toSet());
				userIds.remove(user.getId());
				userIds.remove(feedCreatorId);
				mongoTemplate.updateMulti(Query.query(Criteria.where("feedId").is(feedId).and("belongUserId").in(userIds)), update, FeedDoc.class);
				//推送给参与人
				if (user.getId() != feedCreatorId) {
					ImMessage msg = messageFactory.referFeedPraiseNotice(dbPraise,dbFeed,feedCreatorId, user);
					producerManger.sendForwardAndStoreMsg(msg, feedCreatorId);
				}
				//推送给参与人止
			});
		} catch (Exception e) {
			log.error("點讚朋友圈失敗：{}", e.getMessage(), e);
		}
		return Result.createSuccessData(feedService.getOneFeed(feedId, loginUserId));
    }

    @Override
    public Result cancelPraise(long feedId, long userId) {
        Query query = Query.query(Criteria.where("feedId").is(feedId));
		FeedDoc one = mongoTemplate.findOne(query, FeedDoc.class);
		if (Func.isEmpty(one) || one.getStatus() == -1) {
			return Result.createFail(TipConstant.FEED_IS_DEL);
		}
		Update update = new Update();
        List<FeedPraiseDoc> feedPraiseList = one.getImFeedPraises();
		Optional<FeedPraiseDoc> first = feedPraiseList.parallelStream().filter(praise -> praise.getUserId() == userId).findFirst();
		if (first.isPresent()) {
			FeedPraiseDoc praise = first.get();
			mongoTemplate.updateMulti(query, update.pull("imFeedPraises", praise), FeedDoc.class);
		}
		deleteFeedPraise(feedId,userId);
		return Result.createSuccessData(feedService.getOneFeed(feedId, userId));
    }

    @Override
    public boolean removeFeedPraise(Long feedId) {
        List<FeedPraise> list = this.list(Wrappers.<FeedPraise>lambdaQuery().eq(FeedPraise::getFeedId, feedId));
        if (list.size() == 0) {
            return true;
        }
        List<Long> ids = list.stream().map(item -> item.getId()).collect(Collectors.toList());
        boolean remove = this.removeByIds(ids);
        if (remove) {
            mongoTemplate.remove(Query.query(Criteria.where("_id").in(ids)), FeedPraiseDoc.class);
        }
        return remove;
    }

    @Override
    public List<FeedPraiseVO> getFeedPraiseList(Set<String> ids, Long feedId, boolean isPublic) {
        List<FeedPraise> list = this.list(Wrappers.<FeedPraise>lambdaQuery()
                .eq(FeedPraise::getFeedId, feedId)
                .in(!isPublic, FeedPraise::getUserId, ids)
        );
		List<FeedPraiseVO> listVOS = list.stream().map(item -> {
			FeedPraiseVO feedPraiseVO = new FeedPraiseVO();
			feedPraiseVO.setId(item.getId());
			feedPraiseVO.setFeedId(item.getFeedId());
			feedPraiseVO.setUserId(item.getUserId());
			feedPraiseVO.setUserHeadUrl(item.getUserHeadUrl());
			feedPraiseVO.setUserName(item.getUserName());
			feedPraiseVO.setCreateTime(item.getCreateTime());
			return feedPraiseVO;
		}).collect(Collectors.toList());
		return listVOS;
    }

    @Override
    public Integer statisticsPraiseNum(Long userId) {
        QueryWrapper<FeedPraise> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("count(user_id) as praise_num")
                .inSql("feed_id", "SELECT id FROM `im_feed` where user_id = " + userId);
        Map<String, Object> map = this.getMap(queryWrapper);
        return Integer.parseInt(map.getOrDefault("praise_num", "0").toString());
    }

	@Override
	public PgPage<FeedPraiseVO> getPraisePersonList(long feedId, PageDTO pageDTO) {
		Page<FeedPraise> recordPage = this.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()), Wrappers.<FeedPraise>lambdaQuery()
			.eq(FeedPraise::getFeedId,feedId)
		);
		List<FeedPraiseVO> listVOS = recordPage.getRecords()
			.parallelStream().map(item -> {
				FeedPraiseVO feedPraiseVO = new FeedPraiseVO();
				feedPraiseVO.setUserName(item.getUserName());
				feedPraiseVO.setUserHeadUrl(item.getUserHeadUrl());
				feedPraiseVO.setUserId(item.getUserId());
				feedPraiseVO.setCreateTime(item.getCreateTime());
				feedPraiseVO.setFeedId(item.getFeedId());
				feedPraiseVO.setId(item.getId());
				return feedPraiseVO;
			}).collect(Collectors.toList());
		IPage<FeedPraiseVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(listVOS));
	}

	@Override
	public Integer countPraise(Long feedId) {
		return this.lambdaQuery().eq(FeedPraise::getFeedId,feedId).count();
	}
}
