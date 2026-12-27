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
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.feed.vo.FeedDetailVO;
import org.springblade.im.feed.vo.FeedVO;

import java.util.List;
import java.util.Map;

/**
 * 朋友圈 Mapper 接口
 *
 * @author BladeX
 * @since 2020-07-09
 */
public interface FeedMapper extends BaseMapper<Feed> {

	/**
	 * 自定义分页
	 *
	 * @return
	 */
	List<FeedVO> selectFeedPage(IPage page, @Param(Constants.WRAPPER) Wrapper<FeedVO> wrapper);

	Map<String, Object> getFeedAlbum(@Param("userId") long userId);

	Map<String, Object> selectFeedAuth(@Param("userId") long userId, @Param("friendId") long friendId);

	List<FeedDetailVO> getFriendFeed(@Param("page") IPage page, @Param("userId") long userId, @Param("friendId") long friendId);

	List<FeedDetailVO> getPublicFeed(@Param("page") IPage page, @Param("userId") long userId, @Param("friendId") long friendId);

	Feed selectOneFeed(@Param("userId") Long userId, @Param("feeId") Long feeId);

	List<FeedVO> selectYesterdayPraiseMostList(@Param("userId") long userId);

	List<Map<String, Object>> selectPraisMostList(List<Long> list);

	List<FeedVO> selectAllIndexLife(List<Long> list);

	List<FeedVO> selectNotContainBlacklist(@Param("userId") Long userId, @Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("limit") Integer limit);
}
