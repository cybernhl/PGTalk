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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.MoviePraiseMapper;
import org.springblade.im.movie.entity.MoviePraise;
import org.springblade.movie.service.IMovieCommentService;
import org.springblade.movie.service.IMoviePraiseService;
import org.springblade.movie.service.IMovieSetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 影片点赞 服务实现类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Service
public class MoviePraiseServiceImpl extends ServiceImpl<MoviePraiseMapper, MoviePraise> implements IMoviePraiseService {

	@Autowired
	private IMovieSetService movieSetService;

	@Autowired
	private IMovieCommentService movieCommentService;

	private MoviePraise getMoviePraise(Long userId, Long movieId, Long movieSetId, Long commentId) {
		return this.lambdaQuery().eq(MoviePraise::getUserId, userId).eq(MoviePraise::getMovieId, movieId).eq(MoviePraise::getMovieSetId, movieSetId).eq(MoviePraise::getCommentId, commentId).one();
	}

	@Override
	@RedisLock(value = "MovieAddCancelPraiseLock:", param = "#userId")
	public boolean addCancelPraise(Long userId, Long movieId, Long movieSetId, Long commentId, Integer status) {
		MoviePraise moviePraise = getMoviePraise(userId, movieId, movieSetId, commentId);
		LocalDateTime now = LocalDateTime.now();
		boolean isMovie = commentId == 0;
		if (Func.isEmpty(moviePraise)) {
			moviePraise = new MoviePraise();
			moviePraise.setMovieId(movieId);
			moviePraise.setCommentId(commentId);
			moviePraise.setMovieSetId(movieSetId);
			moviePraise.setUserId(userId);
			moviePraise.setCreateTime(now);
			if (isMovie) {
				moviePraise.setPraiseType(0);
			} else {
				moviePraise.setPraiseType(1);
			}
		}
		moviePraise.setUpdateTime(now);
		moviePraise.setStatus(status);
		boolean saveOrUpdate = this.saveOrUpdate(moviePraise);
		if (saveOrUpdate) {
			boolean isPraise = status == 1;
			if (isMovie) {
				movieSetService.updatePraiseNum(movieId, movieSetId, isPraise);
			} else {
				movieCommentService.updatePraiseNum(commentId, isPraise);
			}
		}
		return saveOrUpdate;
	}

	@Override
	public Integer isMoviePraise(Long userId, Long movieId, Long movieSetId, Integer praiseType) {
		return this.lambdaQuery().eq(MoviePraise::getUserId, userId)
			.eq(MoviePraise::getMovieId, movieId)
			.eq(MoviePraise::getMovieSetId, movieSetId)
			.eq(MoviePraise::getPraiseType, praiseType)
			.eq(MoviePraise::getStatus, IsEnable.enabled.getCode())
			.last("Limit 1").oneOpt().map(MoviePraise::getStatus).orElse(0);
	}
}
