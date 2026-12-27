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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.user.entity.UserStatistics;
import org.springblade.im.user.vo.UserStatisticsVO;

import java.util.List;


/**
 * 用户登录统计 服务类
 *
 * @author BladeX
 * @since 2020-09-07
 */
public interface IUserStatisticsService extends IService<UserStatistics> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userLoginCount
	 * @return
	 */
	IPage<UserStatisticsVO> selectUserLoginCountPage(IPage<UserStatisticsVO> page, UserStatisticsVO userLoginCount);

	/**
	 * 按小时生成登录统计
	 */
	void generateSummaryGraphByHour();

	/**
	 * 按天生成登录统计
	 */
	void generateSummaryGraphByDay();

	/**
	 * 查询按小时统计
	 *
	 * @return
	 */
	List<UserStatisticsVO> selectUserLoginCountByHour();

	/**
	 * 查询按天统计
	 *
	 * @return
	 */
	List<UserStatisticsVO> selectUserLoginCountByDay(int type);

	List<UserStatisticsVO> selectUserLoginCountByHour(int type);

	/**
	 * 按天生成每天注册用户
	 */
	void generateRegisterCountByDay();

	/**
	 * 按天生成每天新增商家
	 */
	void generateBusinessCountByDay();

	void generateOnlineUserByHour();

}
