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

import org.springblade.im.movie.entity.MoviePraise;
import org.springblade.im.movie.vo.MoviePraiseVO;
import org.springblade.im.mapper.MoviePraiseMapper;
import org.springblade.im.service.IMoviePraiseService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.MoviePraiseExcelVo;

import java.util.List;

/**
 * 影片点赞 服务实现类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Service
public class MoviePraiseServiceImpl extends ServiceImpl<MoviePraiseMapper, MoviePraise> implements IMoviePraiseService {

	@Override
	public IPage<MoviePraiseVO> selectMoviePraisePage(IPage<MoviePraiseVO> page, MoviePraiseVO moviePraise) {
		return page.setRecords(baseMapper.selectMoviePraisePage(page, moviePraise));
	}

    @Override
    public List<MoviePraiseExcelVo> exportMoviePraise(MoviePraise moviePraise) {
        return baseMapper.exportMoviePraise(Condition.getQueryWrapper(moviePraise));
    }
}
