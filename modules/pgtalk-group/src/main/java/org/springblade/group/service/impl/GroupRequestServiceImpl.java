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
package org.springblade.group.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.group.service.IGroupRequestService;
import org.springblade.group.utils.MessageFactory;
import org.springblade.im.group.entity.GroupRequest;
import org.springblade.im.group.vo.GroupRequestVO;
import org.springblade.im.mapper.GroupRequestMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 群組邀請記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-10-26
 */
@Service
public class GroupRequestServiceImpl extends ServiceImpl<GroupRequestMapper, GroupRequest> implements IGroupRequestService {

	@Autowired
	private ProducerManger producerManger;

	@Autowired
	private MessageFactory factory;

	@Override
	public boolean deleteGroupRequest(Long groupId, Long friendId) {
		return this.remove(Wrappers.<GroupRequest>lambdaQuery().eq(GroupRequest::getGroupId, groupId).eq(GroupRequest::getFriendId, friendId));
	}

	@Override
	public List<Long> getGroupRequestList(Long groupId, Long userId, List<Long> friendIds) {
		return this.lambdaQuery()
			.eq(GroupRequest::getGroupId, groupId)
			.eq(GroupRequest::getUserId, userId)
			.in(GroupRequest::getFriendId, friendIds)
			.list().stream().map(GroupRequest::getFriendId).collect(Collectors.toList());
	}


	private GroupRequest getGroupRequest(Long groupId, Long userId, Long friendId) {
		return this.lambdaQuery().eq(GroupRequest::getGroupId, groupId).eq(GroupRequest::getUserId, userId).eq(GroupRequest::getFriendId, friendId).one();
	}

	@Override
	public PgPage<GroupRequestVO> getGroupRequestPage(Long userId, Long groupId, String keyword, PageDTO pageDTO) {
		IPage<GroupRequestVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		page.setRecords(baseMapper.getGroupRequestList(page, userId, groupId, keyword, Func.isNotBlank(keyword) && !"0".equals(keyword) ? keyword.replaceFirst("^0*", "") : keyword));
		return PgPage.of(page);
	}

	@Override
	public boolean withdrawGroupRequest(Long groupId, Long userId, Long friendId) {
		GroupRequest groupRequest = getGroupRequest(groupId, userId, friendId);
		if (Func.isEmpty(groupRequest)) {
			return false;
		}
		String applyMsg = groupRequest.getApplyMsg();
		boolean remove = this.removeById(groupRequest);
		if (remove) {
			ImMessage message = JsonUtil.parse(applyMsg, ImMessage.class);
			if (Func.isNotEmpty(message)) {
				ImUser user = PGTalkUserCache.getImUser(userId);
				ImMessage withdrawMsg = factory.withdrawMsg(user, friendId, message);
				producerManger.sendForwardAndStoreMsg(withdrawMsg, friendId);
			}
		}
		return remove;
	}

	@Override
	public boolean deleteUserGroupRequest(Long userId, Long friendId) {
		return this.remove(Wrappers.<GroupRequest>lambdaQuery()
			.or(item -> item.eq(GroupRequest::getUserId, userId).eq(GroupRequest::getFriendId, friendId))
			.or(item -> item.eq(GroupRequest::getUserId, friendId).eq(GroupRequest::getFriendId, userId))
		);
	}

	@Override
	public boolean deleteUserGroupRequest(Long userId) {
		return this.remove(Wrappers.<GroupRequest>lambdaQuery().eq(GroupRequest::getUserId, userId).or().eq(GroupRequest::getFriendId, userId));
	}
}
