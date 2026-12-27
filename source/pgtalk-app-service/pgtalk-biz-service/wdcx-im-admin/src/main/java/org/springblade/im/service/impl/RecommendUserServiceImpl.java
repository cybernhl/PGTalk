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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.RecommendUserVO;
import org.springblade.im.mapper.RecommendUserMapper;
import org.springblade.im.service.IFeedService;
import org.springblade.im.service.IGroupMemberService;
import org.springblade.im.service.IRecommendUserService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 名人堂 服务实现类
 *
 * @author BladeX
 * @since 2021-04-15
 */
@Service
public class RecommendUserServiceImpl extends ServiceImpl<RecommendUserMapper, RecommendUser> implements IRecommendUserService {

	@Autowired
	private IUserService userService;
	@Autowired
	private IFeedService feedService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private IGroupMemberService groupMemberService;

	@Override
	public IPage<RecommendUserVO> selectRecommendUserPage(IPage<RecommendUserVO> page, RecommendUserVO recommendUser) {
		QueryWrapper<RecommendUserVO> queryWrapper = getQueryWrapper(recommendUser);
		return page.setRecords(baseMapper.selectRecommendUserPage(page, queryWrapper));
	}

	@Override
	public RecommendUserVO selectRecommendUserOne(RecommendUserVO recommendUser) {
		QueryWrapper<RecommendUserVO> queryWrapper = getQueryWrapper(recommendUser);
		return baseMapper.selectRecommendUserPage(null, queryWrapper).get(0);
	}

	@Override
	public boolean saveUser(RecommendUser recommendUser) {
		ImUser user = userService.getById(recommendUser.getUserId());
		if (user == null) {
			return false;
		}
		RecommendUser dbUser = baseMapper.selectOne(new QueryWrapper<>(new RecommendUser().setUserId(recommendUser.getUserId())));
		if (dbUser != null) {
			return false;
		}
		boolean save = save(recommendUser);
		if (save) {
			processOfficial(recommendUser, user);
		}
		return true;
	}

	private void processOfficial(RecommendUser recommendUser, ImUser user) {
		Integer isOfficialStar = recommendUser.getIsOfficialStar();
		if (Func.isNotEmpty(isOfficialStar) && !user.getIsOfficialStar().equals(isOfficialStar)) {
			user.setIsOfficialStar(isOfficialStar);
			userService.updateById(user);
			Long userId = recommendUser.getUserId();
			PGTalkUserCache.cleanCacheUser(userId);
			asyncTaskExecutor.execute(() -> {
				feedService.updateFeedOfficial(userId, isOfficialStar);
				groupMemberService.refreshGroupMemberCache(userId, isOfficialStar);
			});
		}
	}

	@Override
	public boolean saveOrUpdateUser(RecommendUser recommendUser) {
		if (recommendUser.getId() == null) {
			return this.saveUser(recommendUser);
		}
		boolean update = updateById(recommendUser);
		if (update) {
			ImUser user = userService.getById(recommendUser.getUserId());
			processOfficial(recommendUser, user);
		}
		return update;
	}

	private QueryWrapper<RecommendUserVO> getQueryWrapper(RecommendUserVO recommendUserVO) {
		QueryWrapper<RecommendUserVO> queryWrapper = Condition.getQueryWrapper(recommendUserVO);
		if (recommendUserVO.getId() != null) {
			queryWrapper.eq("ru.id", recommendUserVO.getId());
		}
		if (recommendUserVO.getUserId() != null) {
			queryWrapper.eq("u.id", recommendUserVO.getUserId());
		}
		if (StringUtil.isNotBlank(recommendUserVO.getNickName())) {
			queryWrapper.like("u.nickName", recommendUserVO.getNickName());
		}
		if (recommendUserVO.getStatus() != null) {
			queryWrapper.eq("ru.status", recommendUserVO.getStatus());
		}
		if (Func.isNotBlank(recommendUserVO.getStartTime())) {
			queryWrapper.ge("ru.create_time", recommendUserVO.getStartTime());
		}
		if (Func.isNotBlank(recommendUserVO.getEndTime())) {
			queryWrapper.lt("ru.create_time", recommendUserVO.getEndTime());
		}
		if (Func.isNotEmpty(recommendUserVO.getIsOfficialStar())) {
			queryWrapper.eq("ru.is_official_star", recommendUserVO.getIsOfficialStar());
		}
		return queryWrapper;
	}

}
