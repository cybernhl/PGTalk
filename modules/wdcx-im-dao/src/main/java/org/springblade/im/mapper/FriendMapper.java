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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.FriendExcelVo;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.vo.FriendVO;

import java.util.List;
import java.util.Map;

/**
 * 好友列表 Mapper 接口
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface FriendMapper extends BaseMapper<Friend> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<FriendVO> selectFriendPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<FriendVO> wrapper);

	/**
	 * 導出
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<FriendExcelVo> exportFriend(@Param(Constants.WRAPPER) Wrapper<FriendVO> queryWrapper);

	List<Long> selectBlackListWithMe(@Param("userId") Long userId);

	List<Long> selectBlackListByFriend(@Param("userId") Long userId);

	List<Long> selectUfeedPrivList(@Param("userId") Long userId);

	List<Long> selectFeedPrivList(@Param("userId") Long userId);

	List<Long> selectMyFeedPrivList(@Param("userId") Long userId);

	List<Long> selectFriendFeedPrivList(@Param("userId") Long userId);

	List<Friend> selectFriendList(@Param("userId") long userId);

	Friend selectFriend(@Param("userId") long userId, @Param("friendId") long friendId);

	Map<String, Object> selectFeedAuth(@Param("userId") Long userId, @Param("friendId") Long friendId);

	int updateFriendGroup(@Param("updateGroupId") Long updateGroupId, @Param("whereUserId") Long whereUserId, @Param("whereGroupId") Long whereGroupId);

	List<Map<String, Object>> selectFriendInfo(@Param("userId") Long userId, @Param("groupId") Long groupId);

	List<Map<String, Object>> selectFriendInfoList(@Param("userId") Long userId,@Param("userList") List<Long> userList);

	int updateFriendReceiveTip(@Param("receiveTip") Integer receiveTip, @Param("userId") Long userId, @Param("friendId") Long friendId);

	List<Map<String, Object>> selectBlackList(@Param("userId") long userId);

	List<Map<String,Object>> selectFriendListByTime(@Param("begTime") Long begTime,@Param("userId") Long userId);

	List<Long> selectFriendIdList(@Param("userId") long userId);

	List<Long> selectFriendCountList();

	List<FriendVO> selectAllUserFriend();
}
