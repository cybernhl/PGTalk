package org.springblade.movie.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.movie.entity.MovieSearchRecord;
import org.springblade.movie.service.IMovieSearchRecordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 影片搜索記錄
 *
 * @author Tyd
 * @date 2021/12/20 14:05
 */
@Api(tags = "影片搜索記錄")
@RestController
@AllArgsConstructor
@RequestMapping("/movieSearch")
public class MovieSearchController {

	private final IMovieSearchRecordService movieSearchRecordService;

	@ApiOperation("搜索記錄")
	@GetMapping("/list")
	public Result<List<MovieSearchRecord>> list(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(movieSearchRecordService.getMovieSearchRecordList(loginUserId));
	}

	@ApiOperation("移除搜索記錄")
	@GetMapping("/remove/{recordId}")
	public Result<Boolean> remove(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long recordId) {
		return Result.data(movieSearchRecordService.cleanRecord(loginUserId, recordId));
	}

	@ApiOperation("清除所有記錄")
	@GetMapping("/removeAll")
	public Result<Boolean> removeAll(@ApiIgnore @LoginUser Long loginUserId) {
		return Result.data(movieSearchRecordService.cleanAllRecord(loginUserId));
	}
}
