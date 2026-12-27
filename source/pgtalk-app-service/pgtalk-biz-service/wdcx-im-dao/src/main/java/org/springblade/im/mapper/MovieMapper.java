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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.MovieExcelVo;
import org.springblade.im.movie.entity.Movie;
import org.springblade.im.movie.vo.MovieDetailVO;
import org.springblade.im.movie.vo.MovieVO;

import java.util.List;

/**
 * 影片 Mapper 接口
 *
 * @author BladeX
 * @since 2021-10-21
 */
public interface MovieMapper extends BaseMapper<Movie> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param movie
	 * @return
	 */
	List<MovieVO> selectMoviePage(IPage page, MovieVO movie);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<MovieExcelVo> exportMovie(@Param(Constants.WRAPPER) Wrapper<Movie> wrapper);

	List<MovieDetailVO> getMovieList(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<Movie> wrapper);
}
