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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.MovieSearchRecordMapper;
import org.springblade.im.movie.entity.MovieSearchRecord;
import org.springblade.movie.service.IMovieSearchRecordService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 影片搜索記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-07-21
 */
@Service
public class MovieSearchRecordServiceImpl extends ServiceImpl<MovieSearchRecordMapper, MovieSearchRecord> implements IMovieSearchRecordService {

	@Override
	@Cacheable(cacheNames = "MovieSearchRecordCache#86400", key = "#userId", unless = "#result?.size() == 0")
	public List<MovieSearchRecord> getMovieSearchRecordList(Long userId) {
		return this.lambdaQuery().eq(MovieSearchRecord::getUserId, userId).orderByAsc(MovieSearchRecord::getCreateTime).list();
	}

	@Override
	@CacheEvict(cacheNames = "MovieSearchRecordCache", key = "#userId")
	public void saveRecord(Long userId, String keyword) {
		keyword = keyword.trim();
		MovieSearchRecord movieSearchRecord = this.lambdaQuery()
			.eq(MovieSearchRecord::getUserId, userId)
			.eq(MovieSearchRecord::getKeyword, keyword)
			.last("Limit 1")
			.one();
		if (Func.isEmpty(movieSearchRecord)) {
			movieSearchRecord = new MovieSearchRecord();
			movieSearchRecord.setUserId(userId);
			movieSearchRecord.setKeyword(keyword);
		}
		movieSearchRecord.setCreateTime(LocalDateTime.now());
		this.saveOrUpdate(movieSearchRecord);
	}

	@Override
	@CacheEvict(cacheNames = "MovieSearchRecordCache", key = "#userId")
	public boolean cleanRecord(Long userId, Long recordId) {
		return this.remove(Wrappers.lambdaQuery(MovieSearchRecord.class).eq(MovieSearchRecord::getId, recordId).eq(MovieSearchRecord::getUserId, userId));
	}

	@Override
	@CacheEvict(cacheNames = "MovieSearchRecordCache", key = "#userId")
	public boolean cleanAllRecord(Long userId) {
		return this.remove(Wrappers.lambdaQuery(MovieSearchRecord.class).eq(MovieSearchRecord::getUserId, userId));
	}
}
