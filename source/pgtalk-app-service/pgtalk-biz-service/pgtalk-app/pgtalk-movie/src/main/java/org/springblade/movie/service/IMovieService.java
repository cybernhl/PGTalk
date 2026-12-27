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
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.mp.support.BladePage;
import org.springblade.im.movie.dto.BuyMovieDTO;
import org.springblade.im.movie.entity.Movie;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieDetailVO;

import java.util.List;

/**
 * 内购商品 服务类
 *
 * @author BladeX
 * @since 2021-05-31
 */
public interface IMovieService extends IService<Movie> {

	BladePage<MovieDetailVO> getMovieList(String keyword, PageDTO pageDTO);

	PgPage<MovieDetailVO> getMovieList(String keyword, Integer category, Integer movieCategory, Integer movieType, PageDTO pageDTO);

	MovieDetailVO detail(Long userId, Long movieId);

	Result<String> buyMovie(Long userId, BuyMovieDTO buyMovieDTO);
    Result pgpBuyMovie(Long userId, Long businessId, BuyMovieDTO buyMovieDTO, MovieSet movieSet);
	Result diamondBuyMovie(Long userId, Long businessId, MovieSet movieSet);
	MovieDetailVO getGoodsMovie(Integer movieCategory);

	PgPage<MovieDetailVO> getCourseRecommend(Integer recommend, PageDTO pageDTO);

	List<MovieDetailVO> getPayMovie();

}
