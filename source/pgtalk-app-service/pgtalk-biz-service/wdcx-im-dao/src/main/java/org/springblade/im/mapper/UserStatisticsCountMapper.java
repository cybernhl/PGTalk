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
import org.springblade.im.user.entity.UserStatistics;
import org.springblade.im.user.vo.UserStatisticsVO;

import java.util.List;


/**
 * 用户登录统计 Mapper 接口
 *
 * @author BladeX
 * @since 2020-09-07
 */
public interface UserStatisticsCountMapper extends BaseMapper<UserStatistics> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userLoginCount
	 * @return
	 */
	List<UserStatisticsVO> selectUserLoginCountPage(IPage page, UserStatisticsVO userLoginCount);

	/**
	 * 按小时统计
	 *
	 * @param wrapper
	 * @return
	 */
	List<UserStatisticsVO> selectUserLoginCountByHour(@Param(Constants.WRAPPER) Wrapper<UserStatistics> wrapper);

	/**
	 * 按天统计
	 *
	 * @param wrapper
	 * @return
	 */
	List<UserStatisticsVO> selectUserLoginCountByDay(@Param(Constants.WRAPPER) Wrapper<UserStatistics> wrapper);
}
