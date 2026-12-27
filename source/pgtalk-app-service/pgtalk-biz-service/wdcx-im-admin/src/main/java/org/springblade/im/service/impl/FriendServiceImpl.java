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
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.FriendExcelVo;
import org.springblade.im.feed.feign.IFeedClient;
import org.springblade.im.friend.dto.FriendDTO;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.vo.FriendVO;
import org.springblade.im.mapper.FriendMapper;
import org.springblade.im.service.IFeedFansService;
import org.springblade.im.service.IFriendService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.DictCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 好友列表 服务实现类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements IFriendService {

	@Autowired
	private IFeedFansService feedFansService;

	@Override
	public IPage<FriendVO> selectFriendPage(IPage<FriendVO> page, FriendDTO friend) {

		QueryWrapper<FriendVO> queryWrapper = getFriendQw(friend);
		return page.setRecords(baseMapper.selectFriendPage(page, queryWrapper));
	}

	/**
	 * 查詢條件
	 *
	 * @author Tyd
	 * @date 2020/5/13 18:02
	 */
	private QueryWrapper<FriendVO> getFriendQw(FriendDTO friend) {
		QueryWrapper<FriendVO> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(friend.getNickName()), "b.nickName", friend.getNickName())
			.like(Func.isNotBlank(friend.getMobile()), "b.mobile", friend.getMobile())
			.like(Func.isNotBlank(friend.getRemark()), "a.remark", friend.getRemark())
			.eq(Func.isNotEmpty(friend.getFriendId()), "b.id", friend.getFriendId())
			.eq(Func.isNotEmpty(friend.getIsBlack()), "a.isBlack", friend.getIsBlack())
			.between(Func.isNotEmpty(friend.getStartTime()) && Func.isNotEmpty(friend.getEndTime()), "a.createTime", friend.getStartTime(), friend.getEndTime())
			.eq(Func.isNotEmpty(friend.getUserId()), "a.userId", friend.getUserId())
			.eq("a.isFriend", "1")
		;
		return queryWrapper;
	}


	@Override
	public List<FriendExcelVo> exportFriend(FriendDTO friendDTO) {
		QueryWrapper<FriendVO> queryWrapper = getFriendQw(friendDTO);
		List<FriendExcelVo> friendExcelVoList = baseMapper.exportFriend(queryWrapper);
		friendExcelVoList.forEach(friend -> {
			friend.setReceiveTip(DictCache.getValue("friend_receive_tip", friend.getReceiveTip()));
			friend.setIsBlack(DictCache.getValue("friend_black", friend.getIsBlack()));
			friend.setFeedPriv(DictCache.getValue("friend_feed_private", friend.getFeedPriv()));
			friend.setUfeedPriv(DictCache.getValue("friend_my_feed_private", friend.getUfeedPriv()));
		});
		return friendExcelVoList;
	}

	/**
	 * 補齊好友列表互相追蹤
	 */
	@Override
	public void repairFriendSubscribe() {
		//查詢出所有是好友但未互相追蹤的
		List<FriendVO> list = baseMapper.selectAllUserFriend();
		for (FriendVO friendVO : list) {
			feedFansService.subscribe(friendVO.getUserId(),friendVO.getFriendId());
		}
	}
}
