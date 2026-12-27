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
import org.springblade.common.enums.IsEnable;
import org.springblade.im.live.entity.LiveSpecialEfficacy;
import org.springblade.im.mapper.LiveSpecialEfficacyMapper;
import org.springblade.live.model.vo.SpecialEfficacyVO;
import org.springblade.live.service.ILiveSpecialEfficacyService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播特效 服务实现类
 *
 * @author BladeX
 * @since 2022-01-19
 */
@Service
public class LiveSpecialEfficacyServiceImpl extends ServiceImpl<LiveSpecialEfficacyMapper, LiveSpecialEfficacy> implements ILiveSpecialEfficacyService {

	@Override
	@Cacheable(cacheNames = "LiveSpecialEfficacyCache#86400", key = "#type", unless = "#result?.size() == 0")
	public List<SpecialEfficacyVO> getLiveSpecialEfficacy(Integer type) {
		return this.lambdaQuery().eq(LiveSpecialEfficacy::getStatus, IsEnable.enabled.getCode()).eq(LiveSpecialEfficacy::getSpecialEfficacyType, type).orderByAsc(LiveSpecialEfficacy::getSort).orderByDesc(LiveSpecialEfficacy::getCreateTime).list().stream().map(item -> {
			SpecialEfficacyVO specialEfficacyVO = new SpecialEfficacyVO();
			specialEfficacyVO.setId(item.getId());
			specialEfficacyVO.setSpecialEfficacyName(item.getSpecialEfficacyName());
			specialEfficacyVO.setImageUrl(item.getImageUrl());
			specialEfficacyVO.setSpecialEfficacyUrl(item.getSpecialEfficacyUrl());
			return specialEfficacyVO;
		}).collect(Collectors.toList());
	}
}
