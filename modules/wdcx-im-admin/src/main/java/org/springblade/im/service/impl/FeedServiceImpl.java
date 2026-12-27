/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.config.LifeConfig;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.vo.FeedVO;
import org.springblade.im.mapper.FeedMapper;
import org.springblade.im.service.IFeedCommentService;
import org.springblade.im.service.IFeedPraiseService;
import org.springblade.im.service.IFeedService;
import org.springblade.mongo.model.document.FeedDoc;
import org.springblade.mongo.model.document.FeedUserDoc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 朋友圈 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Slf4j
@Service
@AllArgsConstructor
public class FeedServiceImpl extends ServiceImpl<FeedMapper, Feed> implements IFeedService {

	private IFeedCommentService feedCommentService;
	private IFeedPraiseService feedPraiseService;
	private MongoTemplate mongoTemplate;
	private BladeStringRedis bladeStringRedis;
	private LifeConfig lifeConfig;

	public static final String LIFE_VIEW_LEADER_BOARD = "lifeViewLeaderboard:";

	private Double getScore(Long feedId) {
		return bladeStringRedis.zScore(LIFE_VIEW_LEADER_BOARD, feedId.toString());
	}

	@Override
	public IPage<FeedVO> selectFeedPage(IPage<FeedVO> page, FeedVO feed) {
		Integer lifePeriod = lifeConfig.getLifePeriod();
		// 时间范围
		Long beginTime = DateUtils.minusDays(DateUtils.now(), lifePeriod).getTime();
		Long endTime = System.currentTimeMillis();
		QueryWrapper<FeedVO> queryWrapper = new QueryWrapper<>();
		queryWrapper.orderByDesc("praiseTotal")
			.lambda()
			.eq(Feed::getStatus,1)
			.eq(Feed::getPriv,4)
			.ge(Feed::getCreateTime,beginTime)
			.le(Feed::getCreateTime,endTime)
			.and(i ->i.ne(FeedVO::getFeedImgs,"").or().ne(FeedVO::getFeedVideo,""))
			.eq(Func.isNotEmpty(feed.getUserId()),Feed::getUserId,feed.getUserId())
			.like(Func.isNotEmpty(feed.getUserName()),Feed::getUserName,feed.getUserName())
			.orderByDesc(FeedVO::getCreateTime)
		;
		List<FeedVO> feedVOList = baseMapper.selectFeedPage(page, queryWrapper);
		List<FeedVO> resultList = new ArrayList<>();
		for (FeedVO feedVO : feedVOList) {
			Double score = getScore(feedVO.getId());
			if (Func.isEmpty(score)) {
				score = 0D;
			}
			int nowScore = feedVO.getPraiseTotal() + (int) Math.ceil(score * 0.5);
			feedVO.setLifeViewsTotal(score.intValue());
			feedVO.setLifePostFactor(nowScore);
			resultList.add(feedVO);
		}
		return page.setRecords(resultList.stream().sorted(Comparator.comparing(FeedVO::getLifePostFactor).reversed()).collect(Collectors.toList()));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean removeFeed(String ids) {
		boolean update = this.update(Wrappers.<Feed>lambdaUpdate().in(Feed::getId, Func.toLongList(ids))
			.set(Feed::getStatus, -1)
			.set(Feed::getOperator, AuthUtil.getUserName())
			.set(Feed::getUpdateTime, System.currentTimeMillis())
		);
		if (update) {
			Query query = Query.query(Criteria.where("feedId").in(Func.toLongList(ids)));
			mongoTemplate.remove(query, FeedDoc.class);
			mongoTemplate.remove(query, FeedUserDoc.class);
			feedCommentService.removeFeedComment(ids);
			feedPraiseService.removeFeedPraise(ids);
		}
		return update;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateFeedOfficial(Long userId, Integer isOfficialStar) {
		Query query = Query.query(Criteria.where("userId").is(userId));
		mongoTemplate.updateMulti(query, Update.update("isOfficialStar", isOfficialStar), FeedDoc.class);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateFeedUserName(Long userId, String nickName) {
		Query query = Query.query(Criteria.where("userId").is(userId));
		this.update(Wrappers.<Feed>lambdaUpdate().set(Feed::getUserName, nickName).eq(Feed::getUserId, userId));
		mongoTemplate.updateMulti(query, Update.update("userName", nickName), FeedDoc.class);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateFeedOfficial(List<Long> userIds, Integer isOfficialStar) {
		Query query = Query.query(Criteria.where("userId").in(userIds));
		mongoTemplate.updateMulti(query, Update.update("isOfficialStar", isOfficialStar), FeedDoc.class);
	}
}
