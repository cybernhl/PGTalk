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
package org.springblade.movie.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.im.mapper.MovieIndexModuleMapper;
import org.springblade.im.movie.entity.MovieIndexModule;
import org.springblade.im.movie.vo.AppMovieModuleVO;
import org.springblade.movie.service.IMovieIndexModuleService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 首頁影視模塊 服务实现类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Service
public class MovieIndexModuleServiceImpl extends ServiceImpl<MovieIndexModuleMapper, MovieIndexModule> implements IMovieIndexModuleService {

	@Override
	@Cacheable(cacheNames = "IndexModuleCache#86400", key = "'movie'", unless = "#result?.size() == 0")
	public List<AppMovieModuleVO> getMovieModuleList() {
		return baseMapper.getMovieIndexModuleList(Wrappers.<MovieIndexModule>query()
			.eq("mim.status", IsEnable.enabled.getCode())
			.eq("m.status", IsEnable.enabled.getCode())
			.orderByAsc("mim.sort")
			.orderByDesc("mim.create_time"));
	}

}
