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
package org.springblade.im.service;

import org.springblade.im.movie.dto.MovieCategoryDTO;
import org.springblade.im.movie.entity.MovieCategory;
import org.springblade.im.movie.vo.MovieCategoryVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.MovieCategoryExcelVo;

import java.util.List;
import java.util.Map;

/**
 * 電影分类表 服务类
 *
 * @author BladeX
 * @since 2022-03-08
 */
public interface IMovieCategoryService extends IService<MovieCategory> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param movieCategory
	 * @return
	 */
	IPage<MovieCategoryVO> selectMovieCategoryPage(IPage<MovieCategoryVO> page, MovieCategoryVO movieCategory);

    /**
     * 导出
     *
     * @param movieCategory
     * @return
     */
    List<MovieCategoryExcelVo> exportMovieCategory(MovieCategory movieCategory);

	boolean removeMovieCategory(String id,String pid,String type);

	boolean	saveMovieCategory(MovieCategoryDTO movieCategoryDTO);

	boolean updateMovieCategory(MovieCategoryDTO movieCategoryDTO);

	boolean submitMovieCategory(MovieCategoryDTO movieCategoryDTO);

	List<MovieCategoryVO> getSecondaryMovieCategoryList(Long pid,Integer type);

}
