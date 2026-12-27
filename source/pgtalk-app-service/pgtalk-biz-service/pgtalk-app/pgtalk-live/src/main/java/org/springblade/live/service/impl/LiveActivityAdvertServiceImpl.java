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
package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.live.entity.LiveActivityAdvert;
import org.springblade.im.mapper.LiveActivityAdvertMapper;
import org.springblade.live.model.vo.LiveActivityAdvertInfoVO;
import org.springblade.live.service.ILiveActivityAdvertService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播活動广告 服务实现类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Service
public class LiveActivityAdvertServiceImpl extends ServiceImpl<LiveActivityAdvertMapper, LiveActivityAdvert> implements ILiveActivityAdvertService {

	@Override
	public PgPage<LiveActivityAdvertInfoVO> getLiveActivityAdvert(Long activityType, PageDTO query) {
		LocalDateTime now = LocalDateTime.now();
		Page<LiveActivityAdvert> advertPage = this.lambdaQuery().eq(LiveActivityAdvert::getStatus, IsEnable.enabled.getCode())
				.le(LiveActivityAdvert::getLaunchTime, now).ge(LiveActivityAdvert::getTakeDownTime, now)
				.apply(activityType > 0, "FIND_IN_SET({0},activity_type)", activityType)
				.orderByAsc(LiveActivityAdvert::getSort, LiveActivityAdvert::getCreateTime)
				.page(new Page<>(query.getPageNo(), query.getPageSize()));
		List<LiveActivityAdvertInfoVO> list = advertPage.getRecords().stream().map(item -> LiveActivityAdvertInfoVO.of(item, now)).collect(Collectors.toList());
		return PgPage.of(new Page<LiveActivityAdvertInfoVO>(query.getPageNo(), query.getPageSize()).setRecords(list));
	}
}
