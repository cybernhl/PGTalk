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
package org.springblade.friend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.friend.service.FriendRequestService;
import org.springblade.im.friend.entity.FriendRequest;
import org.springblade.im.friend.vo.FriendRequestVO;
import org.springblade.im.mapper.FriendRequestMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 服务实现类
 *
 * @author BladeX
 * @since 2021-05-14
 */
@Service
public class FriendRequestServiceImpl extends ServiceImpl<FriendRequestMapper, FriendRequest> implements FriendRequestService {

	@Override
	public PgPage<FriendRequestVO> getFriendRequest(Long userId, Integer pageNo) {
		Page page = new Page(pageNo, 20);
		return PgPage.of(page.setRecords(baseMapper.selectFriendRequestList(userId, page)));
	}

	@Override
	public boolean saveOrUpdateFriendRequest(Long userId, Long friendId, Integer applyStatus, String applyRemark) {
		FriendRequest one = getFriendRequest(userId, friendId);
		LocalDateTime now = LocalDateTime.now();
		if (one == null) {
			FriendRequest friendRequest = new FriendRequest();
			friendRequest.setUserId(userId);
			friendRequest.setFriendId(friendId);
			friendRequest.setApplyRemark(applyRemark);
			friendRequest.setApplyStatus(applyStatus);
			friendRequest.setCreateTime(now);
			friendRequest.setUpdateTime(now);
			return save(friendRequest);
		} else {
			one.setApplyStatus(applyStatus);
			one.setApplyRemark(applyRemark);
			one.setUpdateTime(now);
			return updateById(one);
		}
	}

	@Override
	public boolean updateFriendRequest(Long userId, Long friendId, Integer status) {
		return this.lambdaUpdate().eq(FriendRequest::getUserId, userId).eq(FriendRequest::getFriendId, friendId).set(FriendRequest::getApplyStatus, status).set(FriendRequest::getUpdateTime, LocalDateTime.now()).update();
	}

	public FriendRequest getFriendRequest(Long userId, Long friendId) {
		return this.lambdaQuery().eq(FriendRequest::getUserId, userId).eq(FriendRequest::getFriendId, friendId).last("Limit 1").one();
	}

	/**
	 * 獲取好友id
	 *
	 * @param userId
	 * @return
	 */
	@Override
	public List<Long> getFriendIdList(Long userId) {
		return baseMapper.selectFriendIdList(userId);
	}

	@Override
	public boolean deleteUserFriendRequest(Long userId) {
		return this.remove(Wrappers.lambdaQuery(FriendRequest.class).eq(FriendRequest::getFriendId, userId));
	}

	@Override
	public boolean deleteFriendRequest(Long userId, Long friendId) {
		return this.remove(Wrappers.lambdaQuery(FriendRequest.class).eq(FriendRequest::getUserId, userId).eq(FriendRequest::getFriendId, friendId));
	}

	@Override
	public boolean deleteFriendRequest(Long userId) {
		return this.remove(Wrappers.<FriendRequest>lambdaQuery().eq(FriendRequest::getUserId, userId).or().eq(FriendRequest::getFriendId, userId));
	}

	/**
	 * 好友狀態
	 * @param userId
	 * @param friendId
	 * @return 0 非好友 1 我申請加對方為好友 3 對方申請加我為好友
	 */
	@Override
	public Integer getUserFriendStatus(Long userId, Long friendId) {
		Integer count = this.lambdaQuery()
			.eq(FriendRequest::getUserId, friendId)
			.eq(FriendRequest::getFriendId, userId)
			.eq(FriendRequest::getApplyStatus, 0)
			.count();
		if (count > 0) {
			return 3;
		}
		count = this.lambdaQuery()
			.eq(FriendRequest::getUserId, userId)
			.eq(FriendRequest::getFriendId, friendId)
			.eq(FriendRequest::getApplyStatus, 0)
			.count();
		if (count > 0) {
			return 1;
		}
		return 0;
	}
	@Override
	public Integer getFriendRequestCount(Long userId) {
		return this.lambdaQuery().eq(FriendRequest::getFriendId, userId).eq(FriendRequest::getApplyStatus, 0).count();
	}
}
