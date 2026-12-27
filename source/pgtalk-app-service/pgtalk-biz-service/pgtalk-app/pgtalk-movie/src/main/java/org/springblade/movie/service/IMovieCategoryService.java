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
package org.springblade.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.movie.entity.MovieCategory;
import org.springblade.movie.model.MovieCategoryNodeVO;

import java.util.List;
import java.util.Map;

/**
 * 電影分类表 服务类
 *
 * @author BladeX
 * @since 2022-03-08
 */
public interface IMovieCategoryService extends IService<MovieCategory> {

	List<MovieCategoryNodeVO> getMovieCategoryTree(Integer type);


	List<MovieCategory> getOneMovieCategory(String[] ids,Long pid,Integer type);

	Map<String, String> movieCategoryDetail(Integer type);
}
