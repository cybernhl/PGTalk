package org.springblade.movie.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.DesUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.movie.vo.MovieCommentVO;
import org.springblade.movie.config.MovieConfig;
import org.springblade.movie.model.CommentDTO;
import org.springblade.movie.service.IMovieCommentService;
import org.springblade.movie.service.IMoviePraiseService;
import org.springblade.movie.service.IMovieSetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;


/**
 * 影片操作
 *
 * @author Tyd
 * @date 2021-01-16 16:33
 */
@Api(tags = "影片操作")
@RestController
@RequestMapping("/operating")
public class MovieOperatingController {

	@Autowired
	private IMovieSetService movieSetService;
	@Autowired
	private MovieConfig movieConfig;
	@Autowired
	private IMovieCommentService movieCommentService;
	@Autowired
	private IMoviePraiseService moviePraiseService;


	@ApiOperation("分享")
	@GetMapping(value = "/share/{movieId}")
	public Result<Boolean> shareLife(@PathVariable Long movieId, @RequestParam Long movieSetId, @RequestParam String data) {
		int count;
		try {
			count = Func.toInt(DesUtil.decryptFormBase64(data, movieConfig.getMovieSecretKey()), 1);
		} catch (Exception e) {
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.data(movieSetService.updateShareNum(movieId, movieSetId, count));
	}

	@ApiOperation("評論")
	@PostMapping(value = "/addMovieComment")
	public Result<MovieCommentVO> addMovieComment(@ApiIgnore @LoginUser Long loginUserId, @RequestBody CommentDTO comment) {
		MovieCommentVO data = movieCommentService.addMovieComment(loginUserId, comment);
		if (Func.isEmpty(data)) {
			return Result.createFail(TipConstant.ERROR);
		}
		return Result.data(data);
	}

	@ApiOperation("刪除評論")
	@GetMapping(value = "/delMovieComment")
	public Result<Boolean> delMovieComment(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long commentId) {
		return Result.data(movieCommentService.delMovieComment(loginUserId, commentId));
	}

	@ApiOperation("點讚")
	@GetMapping(value = "/addPraise")
	public Result<Boolean> addPraise(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long movieId, @RequestParam Long movieSetId, @RequestParam(defaultValue = "0") Long commentId) {
		return Result.data(moviePraiseService.addCancelPraise(loginUserId, movieId, movieSetId, commentId, 1));
	}

	@ApiOperation("取消點讚")
	@GetMapping(value = "/cancelPraise")
	public Result<Boolean> cancelPraise(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long movieId, @RequestParam Long movieSetId, @RequestParam(defaultValue = "0") Long commentId) {
		return Result.data(moviePraiseService.addCancelPraise(loginUserId, movieId, movieSetId, commentId, 0));
	}
}
