package org.springblade.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.movie.vo.MovieBuyRecordsVO;
import org.springblade.movie.service.IMovieBuyRecordsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 影片
 *
 * @author Tyd
 * @date 2021/10/22 12:44
 */
@Api(tags = "影片購買記錄")
@RestController
@Slf4j
@RequestMapping("/movieBuyRecords")
public class MovieBuyRecordsController {

	@Autowired
	private IMovieBuyRecordsService movieBuyRecordsService;

	@ApiOperation("購買記錄")
	@GetMapping("getMovieBuyRecords")
	public Result<IPage<MovieBuyRecordsVO>> getMovieBuyRecords(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		return Result.createSuccessData(movieBuyRecordsService.getMovieBuyRecords(pageDTO, loginUserId));
	}

}
