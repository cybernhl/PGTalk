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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.LiveActivityCategory;
import org.springblade.im.mapper.LiveActivityCategoryMapper;
import org.springblade.live.model.vo.LiveActivityCategoryInfoVO;
import org.springblade.live.service.ILiveActivityCategoryService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播活動分類 服务实现类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Service
public class LiveActivityCategoryServiceImpl extends ServiceImpl<LiveActivityCategoryMapper, LiveActivityCategory> implements ILiveActivityCategoryService {

	@Override
	@Cacheable(cacheNames = "LiveActivityCategoryCache#86400", key = "'enable'")
	public List<LiveActivityCategoryInfoVO> getLiveActivityCategoryList() {
		return this.lambdaQuery().orderByAsc(LiveActivityCategory::getSort, LiveActivityCategory::getCreateTime)
			.list().stream().map(item -> new LiveActivityCategoryInfoVO(item.getId(), item.getCategoryName()))
			.collect(Collectors.toList());
	}
}
