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
import org.springblade.feed.service.FeedCommentService;
import org.springblade.feed.service.FeedService;
import org.springblade.feed.utils.MessageFactory;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.entity.FeedComment;
import org.springblade.im.feed.vo.FeedCommentVO;
import org.springblade.im.friend.feign.IFriendClient;
import org.springblade.im.mapper.FeedCommentMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.mongo.model.document.FeedCommentDoc;
import org.springblade.mongo.model.document.FeedDoc;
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
 * @since 2020-12-01
 */
@Slf4j
@Service
public class FeedCommentServiceImpl extends ServiceImpl<FeedCommentMapper, FeedComment> implements FeedCommentService {

    @Autowired
    private IAppUserClient userService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private FeedService feedService;

    @Autowired
    private IFriendClient friendService;

    @Autowired
    private ProducerManger producerManger;

    @Autowired
    private MessageFactory messageFactory;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

    @Override
	@RedisLock(value = "AddFeedCommentLock:", param = "#loginUserId")
    public Result addFeedComment(long feedId, String text, Long loginUserId, long replyId) {
		try {
			ImUser user = PGTalkUserCache.getImUser(loginUserId);
			if (Func.isEmpty(user)) {
				return Result.createFail(TipConstant.USER_NOT_EXIT);
			}
			Feed dbFeed = feedService.getById(feedId);
			if (Func.isEmpty(dbFeed) || dbFeed.getStatus() == -1) {
				return Result.createFail(TipConstant.FEED_IS_DEL);
			}
			ImUser replyUser = null;
			if (replyId > 0) {
				replyUser = PGTalkUserCache.getImUser(replyId);
			}

			boolean isNotPublic = dbFeed.getPriv() != 4;
			if (isNotPublic) {
				//  三方有一方设置了权限或者
				Set<Long> expcets = friendService.getUserBlackList(dbFeed.getUserId(), false).getData();
				if (expcets.contains(user.getId())) {
					return Result.createFail(TipConstant.FEED_CANNOT_COMMENT);
				}
			}
			FeedComment dbComment = new FeedComment();
			dbComment.setCommentText(text);
			dbComment.setCreateTime(System.currentTimeMillis());
			dbComment.setFeedId(feedId);
			dbComment.setReplyUserId(replyId);
			dbComment.setUserId(user.getId());
			dbComment.setUserName(user.getName());
			dbComment.setUserHeadUrl(user.getHeadUrl());
			if (replyUser != null && replyUser.getName() != null) {
				dbComment.setReplyUserName(replyUser.getName());
				dbComment.setReplyUserHeadUrl(replyUser.getHeadUrl());
			}
			save(dbComment);

			FeedCommentDoc comment = new FeedCommentDoc();
			comment.setId(dbComment.getId());
			comment.setCreateTime(dbComment.getCreateTime());
			comment.setCommentText(dbComment.getCommentText());
			comment.setReplyUserId(replyId);
			comment.setUserId(user.getId());
			comment.setUserHeadUrl(dbComment.getUserHeadUrl());
			comment.setUserName(dbComment.getUserName());
			comment.setReplyUserHeadUrl(dbComment.getReplyUserHeadUrl());
			comment.setReplyUserName(dbComment.getReplyUserName());
			comment.setFeedId(dbFeed.getId());
			mongoTemplate.save(comment);

			long feedCreatorId = dbFeed.getUserId();
			Update update = new Update();

			Set<Long> userIdSets = new HashSet<>();
			userIdSets.add(user.getId());
			if (feedCreatorId != loginUserId) {
				userIdSets.add(feedCreatorId);
			}
			if (replyId > 0) {
				userIdSets.add(replyId);
			}
			mongoTemplate.updateMulti(Query.query(Criteria.where("feedId").is(feedId).and("belongUserId").in(userIdSets)), update.push("imFeedComments", comment), FeedDoc.class);
			if (isNotPublic) {
				asyncTaskExecutor.execute(() -> {
					// 评论我朋友的动态,推送给我与好友的交集。
					Set<String> ids = friendService.getMixFriend(feedCreatorId, user.getId(), replyId).getData();
					Set<Long> userIds = ids.stream().map(Func::toLong).collect(Collectors.toSet());
					mongoTemplate.updateMulti(Query.query(Criteria.where("feedId").is(feedId).and("belongUserId").in(userIds)), update.push("imFeedComments", comment), FeedDoc.class);
				});
			}
			int commentType = replyUser != null ? 2 : 1;
			userIdSets.stream().filter(userId -> !userId.equals(loginUserId)).forEach(userId -> {
				ImMessage msg = messageFactory.referFeedCommentNotice(dbFeed, dbComment, userId, user, commentType);
				producerManger.sendForwardAndStoreMsg(msg, userId);
			});
			return Result.createSuccessData(feedService.getOneFeed(feedId, user.getId()));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Result.createFail(TipConstant.ERROR);
	}

    @Override
    public Result delFeedComment(long userId, long commentId) {
		FeedComment dbComment = getById(commentId);
		if (Objects.isNull(dbComment)) {
			return Result.createFail(TipConstant.ERROR);
		}
		if (dbComment.getUserId() != userId) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		Feed dbFeed = feedService.getById(dbComment.getFeedId());
		if (dbFeed.getStatus() == -1) {
			return Result.createFail(TipConstant.FEED_IS_DEL);
		}
		baseMapper.deleteById(commentId);

		Query q = Query.query(Criteria.where("id").is(commentId));
		mongoTemplate.remove(q, FeedCommentDoc.class);

		Update update = new Update();
		Query q1 = Query.query(Criteria.where("feedId").is(dbComment.getFeedId()));
		List<FeedDoc> feeds = mongoTemplate.find(q1, FeedDoc.class);
		if (feeds.size() > 0) {
			for (FeedDoc feed : feeds) {
				List<FeedCommentDoc> comments = feed.getImFeedComments();
				if (comments != null && comments.size() > 0) {
					for (FeedCommentDoc comment : comments) {
						if (comment.getUserId() == userId && comment.getId() == commentId) {
							mongoTemplate.updateMulti(q1, update.pull("imFeedComments", comment), FeedDoc.class);
						}
					}
				}
			}
		}

		long feedCreatorId = dbFeed.getUserId();

		Set<Long> userIdSets = new HashSet<>();
		if (feedCreatorId != userId) {
			userIdSets.add(feedCreatorId);
		}
		if (Func.isNotEmpty(dbComment) && dbComment.getReplyUserId() > 0) {
			userIdSets.add(dbComment.getReplyUserId());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		userIdSets.forEach(destId -> {
			ImMessage message = messageFactory.deleteCommentNotice(user, destId, commentId);
			producerManger.sendForwardMsg(message, destId);
		});

		FeedDoc feed = feedService.getOneFeed(dbComment.getFeedId(), userId);
		if (Objects.isNull(feed)) {
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.createSuccessData(feed);
    }

    @Override
    public boolean removeFeedComment(Long feedId) {
        List<FeedComment> list = this.list(Wrappers.<FeedComment>lambdaQuery().eq(FeedComment::getFeedId, feedId));
        if (list.size() == 0) {
            return true;
        }
        List<Long> ids = list.stream().map(item -> item.getId()).collect(Collectors.toList());
        boolean remove = this.removeByIds(ids);
        if (remove) {
            mongoTemplate.remove(Query.query(Criteria.where("_id").in(ids)), FeedCommentDoc.class);
        }
        return remove;
    }

    @Override
    public List<FeedCommentVO> getFeedCommentList(Set<String> ids, Long feedId, boolean isPublic) {
        List<FeedComment> list = this.list(Wrappers.<FeedComment>lambdaQuery()
                .eq(FeedComment::getFeedId, feedId)
                .and(!isPublic, item -> item.eq(FeedComment::getReplyUserId, 0).in(FeedComment::getUserId, ids).or().in(FeedComment::getReplyUserId, ids).in(FeedComment::getUserId, ids))
        );
		List<FeedCommentVO> listVOS = list.stream().map(item -> {
			FeedCommentVO feedCommentVO = new FeedCommentVO();
			feedCommentVO.setId(item.getId());
			feedCommentVO.setFeedId(item.getFeedId());
			feedCommentVO.setUserId(item.getUserId());
			feedCommentVO.setUserName(item.getUserName());
			feedCommentVO.setUserHeadUrl(item.getUserHeadUrl());
			feedCommentVO.setReplyUserId(item.getReplyUserId());
			feedCommentVO.setReplyUserName(item.getReplyUserName());
			feedCommentVO.setReplyUserHeadUrl(item.getReplyUserHeadUrl());
			feedCommentVO.setCommentText(item.getCommentText());
			feedCommentVO.setCreateTime(item.getCreateTime());
			return feedCommentVO;
		}).collect(Collectors.toList());
		return listVOS;
    }

    @Override
    public Integer statisticsCommentNum(Long userId) {
        QueryWrapper<FeedComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("count(user_id) as comment_num")
                .inSql("feed_id", "SELECT id FROM `im_feed` where user_id = " + userId);
        Map<String, Object> map = this.getMap(queryWrapper);
        return Integer.parseInt(map.getOrDefault("comment_num", "0").toString());
    }

	@Override
	public PgPage<FeedCommentVO> getFeedCommentList(long feedId, PageDTO pageDTO) {
		Page<FeedComment> recordPage = this.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()), Wrappers.<FeedComment>lambdaQuery()
			.eq(FeedComment::getFeedId,feedId)
		);
		List<FeedCommentVO> listVOS = recordPage.getRecords()
			.parallelStream().map(item -> {
				FeedCommentVO feedCommentVO = new FeedCommentVO();
				feedCommentVO.setId(item.getId());
				feedCommentVO.setFeedId(item.getFeedId());
				feedCommentVO.setUserId(item.getUserId());
				feedCommentVO.setUserName(item.getUserName());
				feedCommentVO.setUserHeadUrl(item.getUserHeadUrl());
				feedCommentVO.setReplyUserId(item.getReplyUserId());
				feedCommentVO.setReplyUserName(item.getReplyUserName());
				feedCommentVO.setReplyUserHeadUrl(item.getReplyUserHeadUrl());
				feedCommentVO.setCommentText(item.getCommentText());
				feedCommentVO.setCreateTime(item.getCreateTime());
				return feedCommentVO;
			}).collect(Collectors.toList());
		IPage<FeedCommentVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(listVOS));
	}

}
