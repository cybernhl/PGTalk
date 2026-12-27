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
import org.springblade.im.excel.MovieSetExcelVo;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieSetDetailVO;
import org.springblade.im.movie.vo.MovieSetVO;

import java.util.List;

/**
 *  Mapper 接口
 *
 * @author BladeX
 * @since 2021-10-21
 */
public interface MovieSetMapper extends BaseMapper<MovieSet> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param movieSet
	 * @return
	 */
	List<MovieSetVO> selectMovieSetPage(IPage page, MovieSetVO movieSet);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<MovieSetExcelVo> exportMovieSet(@Param(Constants.WRAPPER) Wrapper<MovieSet> wrapper);

	/**
	 * 影片選集記錄
	 * @param userId
	 * @param movieId
	 * @return
	 */
	List<MovieSetDetailVO> selectMovieSetList(@Param("userId") Long userId, @Param("movieId") Long movieId);

	/**
	 * 影片選集記錄
	 * @param userId
	 * @param movieId
	 * @return
	 */
	MovieSetDetailVO getMovieSetDetail(@Param("userId") Long userId, @Param("movieId") Long movieId, @Param("movieSetId") Long movieSetId);
}
