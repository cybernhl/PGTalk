package org.springblade.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.movie.dto.MovieWatchTimeDTO;
import org.springblade.im.movie.vo.MovieWatchRecordsVO;
import org.springblade.movie.service.IMovieWatchRecordsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 影片
 *
 * @author Tyd
 * @date 2021/10/22 12:44
 */
@Api(tags = "影片觀看記錄")
@RestController
@Slf4j
@RequestMapping("/movieWatchRecords")
public class MovieWatchRecordsController {

	@Autowired
	private IMovieWatchRecordsService movieWatchRecordsService;

	@ApiOperation("觀看記錄")
	@GetMapping("getMovieWatchRecords")
	public Result<IPage<MovieWatchRecordsVO>> getMovieWatchRecords(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		IPage<MovieWatchRecordsVO> page = movieWatchRecordsService.getMovieWatchRecords(pageDTO, loginUserId);
		return Result.createSuccessData(page);
	}

	@ApiOperation("刪除觀看記錄")
	@PostMapping("/removeRecords")
	public Result<String> removeRecords(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		boolean success = movieWatchRecordsService.removeByIds(Func.toLongList(ids));
		return success ? Result.success(TipConstant.SUCCESS) : Result.error(TipConstant.ERROR);
	}

	@ApiOperation("更新觀看進度")
	@PostMapping("/updateWatchTime")
	public Result<String> updateWatchTime (@ApiIgnore @LoginUser Long loginUserId,@RequestBody MovieWatchTimeDTO watchTimeDTO) {
		boolean success = movieWatchRecordsService.updateWatchTime(loginUserId, watchTimeDTO);
		return success ? Result.success(TipConstant.SUCCESS) : Result.error(TipConstant.ERROR);
	}

}
