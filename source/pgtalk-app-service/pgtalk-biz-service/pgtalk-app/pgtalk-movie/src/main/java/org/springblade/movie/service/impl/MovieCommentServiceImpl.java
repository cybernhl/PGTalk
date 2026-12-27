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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.MovieCommentMapper;
import org.springblade.im.movie.entity.MovieComment;
import org.springblade.im.movie.vo.MovieCommentVO;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.movie.model.CommentDTO;
import org.springblade.movie.service.IMovieCommentService;
import org.springblade.movie.service.IMovieSetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 影片評論表 服务实现类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Service
public class MovieCommentServiceImpl extends ServiceImpl<MovieCommentMapper, MovieComment> implements IMovieCommentService {

	@Autowired
	private IMovieSetService movieSetService;

	@Override
	public PgPage<MovieCommentVO> getMovieCommentList(Long userId, Long movieId, Long movieSetId, Long commentId, PageDTO pageDTO) {
		IPage page = new Page(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(baseMapper.getMovieCommentPage(userId, page, Wrappers.lambdaQuery(MovieComment.class)
			.eq(MovieComment::getRootCommentId, commentId)
			.eq(MovieComment::getMovieSetId, movieSetId)
			.eq(MovieComment::getMovieId, movieId)
			.eq(MovieComment::getIsDeleted, 0)
			.orderByDesc(commentId == 0, MovieComment::getCreateTime)
			.orderByAsc(commentId > 0, MovieComment::getCreateTime)
		)));
	}

	@Override
	@RedisLock(value = "MovieCommentLock:", param = "#loginUserId")
	public MovieCommentVO addMovieComment(Long loginUserId, CommentDTO comment) {
		Long replyUserId = comment.getReplyUserId();
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		ImUser replyUser = null;
		if (Func.isNotEmpty(replyUserId) && replyUserId > 0) {
			replyUser = PGTalkUserCache.getImUser(replyUserId);
		}
		MovieComment movieComment = new MovieComment();
		BeanUtil.copy(comment, movieComment);
		movieComment.setUserId(loginUserId);
		movieComment.setUserName(user.getNickName());
		movieComment.setUserHeadUrl(user.getHeadUrl());
		if (Func.isNotEmpty(replyUser)) {
			movieComment.setReplyUserName(replyUser.getNickName());
			movieComment.setReplyUserHeadUrl(replyUser.getHeadUrl());
		}
		movieComment.setPraiseNum(0);
		movieComment.setReplyNum(0);
		movieComment.setCreateTime(LocalDateTime.now());
		movieComment.setIsDeleted(0);
		boolean save = this.save(movieComment);
		if (save) {
			Long commentId = comment.getRootCommentId();
			movieSetService.updateCommentNum(movieComment.getMovieId(), comment.getMovieSetId(), 1,true);
			if (commentId > 0) {
				updateReplyNum(commentId, true);
			}
			MovieCommentVO movieCommentVO = BeanUtil.copy(movieComment, MovieCommentVO.class);
			movieCommentVO.setPraise(0);
			return movieCommentVO;
		}
		return null;
	}

	@Override
	@RedisLock(value = "MovieCommentLock:", param = "#loginUserId")
	public boolean delMovieComment(Long loginUserId, Long commentId) {
		MovieComment movieComment = this.getById(commentId);
		if (Func.isEmpty(movieComment) || !loginUserId.equals(movieComment.getUserId())) {
			return false;
		}
		// 0為根節點 需刪除關聯的子評論
		if (movieComment.getRootCommentId() == 0) {
			int count = this.count(Wrappers.lambdaQuery(MovieComment.class).eq(MovieComment::getId, commentId).or().eq(MovieComment::getRootCommentId, commentId));
			movieSetService.updateCommentNum(movieComment.getMovieId(), movieComment.getMovieSetId(), count, false);
			this.remove(Wrappers.lambdaQuery(MovieComment.class).eq(MovieComment::getId, commentId).or().eq(MovieComment::getRootCommentId, commentId));
		} else {
			this.remove(Wrappers.lambdaQuery(MovieComment.class).eq(MovieComment::getId, commentId));
			updateReplyNum(movieComment.getRootCommentId(), false);
			movieSetService.updateCommentNum(movieComment.getMovieId(), movieComment.getMovieSetId(), 1, false);
		}
		return true;
	}

	private void updateReplyNum(Long commentId, boolean isReply) {
		this.update(Wrappers.lambdaUpdate(MovieComment.class)
			.eq(MovieComment::getId, commentId)
			.gt(!isReply, MovieComment::getReplyNum, 0)
			.setSql(isReply, "reply_num = reply_num + 1")
			.setSql(!isReply, "reply_num = reply_num - 1")
		);
	}


	@Override
	public boolean updatePraiseNum(Long commentId, boolean isPraise) {
		return this.update(Wrappers.lambdaUpdate(MovieComment.class)
			.eq(MovieComment::getId, commentId)
			.gt(!isPraise, MovieComment::getPraiseNum, 0)
			.setSql(isPraise, "praise_num = praise_num + 1")
			.setSql(!isPraise, "praise_num = praise_num - 1")
		);
	}
}
