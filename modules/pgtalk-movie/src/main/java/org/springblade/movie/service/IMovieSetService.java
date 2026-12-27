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
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieSetDetailVO;

import java.util.List;

/**
 * 内购商品 服务类
 *
 * @author BladeX
 * @since 2021-05-31
 */
public interface IMovieSetService extends IService<MovieSet> {

	List<MovieSet> getByMovieId(Long movieId);

	List<MovieSetDetailVO> getMovieSetList(Long userId, Long movieId);

	MovieSetDetailVO getMovieSetDetail(Long userId, Long movieId, Long movieSetId);

	boolean updatePraiseNum(Long movieId, Long movieSetId, boolean isPraise);

	boolean updateCommentNum(Long movieId, Long movieSetId, Integer count, boolean isComment);

	boolean updateShareNum(Long movieId, Long movieSetId, Integer count);
}
