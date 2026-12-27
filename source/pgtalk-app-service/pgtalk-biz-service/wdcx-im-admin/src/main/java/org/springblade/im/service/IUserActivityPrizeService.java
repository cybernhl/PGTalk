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
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.activity.vo.UserActivityPrizeVO;

import java.util.List;

/**
 * 用户奖品记录 服务类
 *
 * @author BladeX
 * @since 2020-04-27
 */
public interface IUserActivityPrizeService extends IService<UserActivityPrize> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userActivityPrize
	 * @return
	 */
	IPage<UserActivityPrizeVO> selectUserActivityPrizePage(IPage<UserActivityPrizeVO> page, UserActivityPrize userActivityPrize);

	/**
	 * 根據用戶id查詢用戶獎品
	 *
	 * @param userId
	 * @return
	 */
	List<UserActivityPrize> getUserPrizeListByUserId(Long userId);
}
