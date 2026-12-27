package org.springblade.movie.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.movie.dto.BuyMovieDTO;
import org.springblade.im.movie.vo.MovieCommentVO;
import org.springblade.im.movie.vo.MovieDetailVO;
import org.springblade.im.movie.vo.MovieSetDetailVO;
import org.springblade.im.movie.vo.MovieTypeVO;
import org.springblade.movie.service.*;
import org.springblade.movie.utils.TokenAuthUtil;
import org.springblade.system.cache.DictCache;
import org.springblade.system.cache.ParamCache;
import org.springblade.system.entity.Dict;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.ArrayList;
import java.util.List;

/**
 * 影片
 *
 * @author Tyd
 * @date 2021/10/22 12:44
 */
@Api(tags = "影片")
@RestController
@Slf4j
@RequestMapping("/movie")
public class MovieController {

	@Autowired
	private IMovieService movieService;
	@Autowired
	private IMovieRegulationService movieRegulationService;
	@Autowired
	private IMovieSearchRecordService movieSearchRecordService;
	@Autowired
	private IMovieCommentService movieCommentService;
	@Autowired
	private IMovieSetService movieSetService;

	@Login
	@ApiOperation("獲取最新影片")
	@GetMapping("getMovieList")
	public Result<BladePage<MovieDetailVO>> getMovieList(@ApiParam("關鍵詞") @RequestParam(required = false) String keyword, PageDTO pageDTO) {
		Long loginUserId = TokenAuthUtil.getUserId();
		if (Func.isNotEmpty(loginUserId) && loginUserId > 0 && Func.isNotBlank(keyword)) {
			movieSearchRecordService.saveRecord(loginUserId, keyword);
		}
		return Result.createSuccessData(movieService.getMovieList(keyword, pageDTO));
	}

	/**
	 * 详情
	 */
	@Login
	@GetMapping("/detail")
	@ApiOperation(value = "獲取影片詳情", notes = "传入movieId")
	public R<MovieDetailVO> detail(@RequestParam Long movieId) {
		Long loginUserId = TokenAuthUtil.getUserId();
		MovieDetailVO detail = movieService.detail(loginUserId, movieId);
		return R.data(detail);
	}

	@ApiOperation("同意服务条款")
	@PostMapping("agreeRegulation")
	@ResponseBody
	public Result<String> agreeRegulation(@ApiIgnore @LoginUser Long loginUserId) {
		boolean agree = movieRegulationService.isAgree(loginUserId);
		if (agree) {
			return Result.success(TipConstant.SUCCESS);
		}
		boolean success = movieRegulationService.saveRegulation(loginUserId);
		if (success) {
			return Result.success(TipConstant.SUCCESS);
		}
		return Result.error(TipConstant.ERROR);
	}

	@ApiOperation("是否已经同意服务条款")
	@GetMapping("getIsAgree")
	public Result<Boolean> getIsAgree(@ApiIgnore @LoginUser Long loginUserId) {
		boolean agree = movieRegulationService.isAgree(loginUserId);
		return Result.data(agree);
	}

	@ApiOperation("購買影片")
	@PostMapping("buyMovie")
	public Result<String> buyMovie(@ApiIgnore @LoginUser Long loginUserId, @RequestBody BuyMovieDTO buyMovieDTO) {
		return movieService.buyMovie(loginUserId, buyMovieDTO);
	}

	@GetMapping("/getMovieTypeList")
	@ApiOperation(value = "獲取影片類型", notes = "传入code")
	public Result<List<MovieTypeVO>> getMovieTypeList(@RequestParam String code) {
		List<Dict> dictList = DictCache.getList(code);
		List<MovieTypeVO> list = new ArrayList<>();
		for (Dict dict : dictList) {
			MovieTypeVO movieTypeVO = new MovieTypeVO()
				.setValue(dict.getDictKey())
				.setName(dict.getDictValue());
			list.add(movieTypeVO);
		}
		return Result.data(list);
	}

	@GetMapping("/getBusinessId")
	@ApiOperation(value = "獲取商家Id", notes = "")
	public Result<String> getBusinessId() {
		String value = ParamCache.getValue(SysConfigEnum.影片商家ID.getCode());
		if (StringUtils.isBlank(value)) {
			return Result.error(TipConstant.ERROR);
		}
		return Result.data(value);
	}


	@ApiOperation("留言區")
	@GetMapping(value = "/getMovieCommentList")
	public Result<PgPage<MovieCommentVO>> getMovieCommentList(@ApiIgnore @LoginUser Long loginUserId, @RequestParam Long movieId, @RequestParam Long movieSetId, @RequestParam(defaultValue = "0") Long commentId, PageDTO pageDTO) {
		return Result.data(movieCommentService.getMovieCommentList(loginUserId, movieId, movieSetId, commentId, pageDTO));
	}

	/**
	 * 详情
	 */
	@Login
	@GetMapping("/movieSetDetail")
	@ApiOperation(value = "獲取影片選集詳情", notes = "传入movieId")
	public R<MovieSetDetailVO> movieSetDetail(@RequestParam Long movieId, @RequestParam Long movieSetId) {
		Long loginUserId = TokenAuthUtil.getUserId();
		return R.data(movieSetService.getMovieSetDetail(loginUserId, movieId, movieSetId));
	}

}
