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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.mapper.UserActivityPrizeMapper;
import org.springblade.im.service.IUserActivityPrizeService;
import org.springblade.im.activity.vo.UserActivityPrizeVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用户奖品记录 服务实现类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Service
public class UserActivityPrizeServiceImpl extends ServiceImpl<UserActivityPrizeMapper, UserActivityPrize> implements IUserActivityPrizeService {

	@Override
	public IPage<UserActivityPrizeVO> selectUserActivityPrizePage(IPage<UserActivityPrizeVO> page, UserActivityPrize userActivityPrize) {

		QueryWrapper<UserActivityPrize> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.groupBy(UserActivityPrize::getUserId)
			.eq(Func.isNotEmpty(userActivityPrize.getUserId()), UserActivityPrize::getUserId, userActivityPrize.getUserId());
		return page.setRecords(baseMapper.selectUserActivityPrizePage(page, queryWrapper));
	}

	@Override
	public List<UserActivityPrize> getUserPrizeListByUserId(Long userId) {
		return this.lambdaQuery().eq(UserActivityPrize::getUserId, userId).list();
	}
}
