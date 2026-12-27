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

import org.springblade.im.mapper.MovieWatchRecordsMapper;
import org.springblade.im.movie.entity.MovieWatchRecords;
import org.springblade.im.movie.vo.MovieWatchRecordsVO;
import org.springblade.im.service.IMovieWatchRecordsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.MovieWatchRecordsExcelVo;

import java.util.List;

/**
 * 影片觀看記錄 服务实现类
 *
 * @author BladeX
 * @since 2021-10-22
 */
@Service
public class MovieWatchRecordsServiceImpl extends ServiceImpl<MovieWatchRecordsMapper, MovieWatchRecords> implements IMovieWatchRecordsService {

	@Override
	public IPage<MovieWatchRecordsVO> selectMovieWatchRecordsPage(IPage<MovieWatchRecordsVO> page, MovieWatchRecordsVO movieWatchRecords) {
		return page.setRecords(baseMapper.selectMovieWatchRecordsPage(page, movieWatchRecords));
	}

    @Override
    public List<MovieWatchRecordsExcelVo> exportMovieWatchRecords(MovieWatchRecords movieWatchRecords) {
        return baseMapper.exportMovieWatchRecords(Condition.getQueryWrapper(movieWatchRecords));
    }
}
