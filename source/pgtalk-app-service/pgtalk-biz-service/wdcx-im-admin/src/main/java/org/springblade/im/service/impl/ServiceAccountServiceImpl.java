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
import lombok.AllArgsConstructor;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.operation.entity.ServiceAccount;
import org.springblade.im.mapper.ServiceAccountMapper;
import org.springblade.im.model.vo.ServiceAccountInfo;
import org.springblade.im.service.IServiceAccountService;
import org.springblade.im.service.IUserService;
import org.springblade.im.operation.vo.ServiceAccountVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 客服账号服务实现类
 *
 * @author BladeX
 * @since 2020-08-20
 */
@Service
@AllArgsConstructor
public class ServiceAccountServiceImpl extends ServiceImpl<ServiceAccountMapper, ServiceAccount> implements IServiceAccountService {

	private IUserService userService;

	private StringRedisTemplate redisTemplate;

	@Override
	public IPage<ServiceAccountVO> selectServiceAccountPage(IPage<ServiceAccountVO> page, ServiceAccountVO serviceAccount) {
		QueryWrapper<ServiceAccount> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.eq(Func.isNotEmpty(serviceAccount.getStatus()), "sa.status", serviceAccount.getStatus())
			.like(Func.isNotBlank(serviceAccount.getNickName()), "u.nickName", serviceAccount.getNickName())
			.eq(Func.isNotEmpty(serviceAccount.getUserId()), "sa.user_id", serviceAccount.getUserId());
		return page.setRecords(baseMapper.selectServiceAccountPage(page, queryWrapper));
	}

	/**
	 * 缓存客服账号
	 *
	 * @author Tyd
	 * @date 2020-08-20 14:10
	 */
	@Override
	public void cacheServiceAccount(Long userId, Integer status) {
		ImUser imUser = userService.getById(userId);
		if (Func.isEmpty(imUser)) {
			return;
		}
		if (YesNoEnum.是.getCode().equals(status)) {
			ServiceAccountInfo accountInfo = new ServiceAccountInfo();
			accountInfo.setUserId(imUser.getId());
			accountInfo.setNickName(imUser.getNickName());
			accountInfo.setAvatar(imUser.getHeadUrl());
			redisTemplate.opsForHash().put(RedisKeyConstant.SERVICE_ACCOUNT, userId.toString(), JsonUtil.toJson(accountInfo));
		} else {
			redisTemplate.opsForHash().delete(RedisKeyConstant.SERVICE_ACCOUNT, userId.toString());
		}
	}

}
