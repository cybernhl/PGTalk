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

import org.springblade.common.enums.YesNoEnum;
import org.springblade.im.mapper.MovieSetMapper;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieSetVO;
import org.springblade.im.service.IMovieSetService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.MovieSetExcelVo;

import java.util.List;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2021-10-21
 */
@Service
public class MovieSetServiceImpl extends ServiceImpl<MovieSetMapper, MovieSet> implements IMovieSetService {

	@Override
	public IPage<MovieSetVO> selectMovieSetPage(IPage<MovieSetVO> page, MovieSetVO movieSet) {
		return page.setRecords(baseMapper.selectMovieSetPage(page, movieSet));
	}

    @Override
    public List<MovieSetExcelVo> exportMovieSet(MovieSet movieSet) {
        return baseMapper.exportMovieSet(Condition.getQueryWrapper(movieSet));
    }

    @Override
    public List<MovieSet> selectByMovieId(Long movieId) {
		return lambdaQuery()
			.eq(MovieSet::getIsDeleted, YesNoEnum.否.getCode())
			.eq(MovieSet::getMovieId,movieId).orderByAsc(MovieSet::getEpisodeNumber).list();
    }
}
