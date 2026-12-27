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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.live.entity.LiveFans;
import org.springblade.im.live.vo.LiveFansVO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 *  Mapper 接口
 *
 * @author BladeX
 * @since 2021-01-22
 */
public interface LiveFansMapper extends BaseMapper<LiveFans> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveFans
	 * @return
	 */
	List<LiveFansVO> selectLiveFansPage(IPage page, LiveFansVO liveFans);

	List<Map<String, Object>> selectUserLiveFansCount(@Param("userIdList") List<Long> userIdList);

	List<Map<String, Object>> selectFansList(IPage<Map<String, Object>> page, @Param("liveUserId") Long liveUserId);

	Integer selectFansCount(@Param("userId") Long userId, @Param("begTime") LocalDateTime begTime, @Param("endTime") LocalDateTime endTime);

	List<LiveFans> selectSubscribeList(@Param("userIdList") List<Long> userIdList, @Param("fansUserId") Long fansUserId);

}
