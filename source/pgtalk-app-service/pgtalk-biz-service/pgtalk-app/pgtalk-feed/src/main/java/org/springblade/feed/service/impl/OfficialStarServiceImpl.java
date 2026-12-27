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
package org.springblade.feed.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.Func;
import org.springblade.feed.model.vo.OfficialStarInfoVO;
import org.springblade.feed.service.IOfficialStarService;
import org.springblade.im.feed.entity.OfficialStar;
import org.springblade.im.mapper.OfficialStarMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 官方標識 服务实现类
 *
 * @author BladeX
 * @since 2022-12-01
 */
@Service
public class OfficialStarServiceImpl extends ServiceImpl<OfficialStarMapper, OfficialStar> implements IOfficialStarService {


	@Override
	@Cacheable(cacheNames = "OfficialStarCache#86400", key = "'enable'")
	public Map<Integer, OfficialStarInfoVO> getOfficialStarMap() {
		return this.lambdaQuery().list().stream()
			.collect(Collectors.toMap(item -> Func.toInt(item.getId()),item -> new OfficialStarInfoVO(item.getStarName(), item.getStarIcon())));
	}
}
