package org.springblade.movie.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.movie.vo.AppMovieModuleVO;
import org.springblade.im.movie.vo.MovieDetailVO;
import org.springblade.movie.model.MovieCategoryNodeVO;
import org.springblade.movie.service.IMovieCategoryService;
import org.springblade.movie.service.IMovieIndexModuleService;
import org.springblade.movie.service.IMovieSearchRecordService;
import org.springblade.movie.service.IMovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 首頁
 *
 * @author Tyd
 * @date 2021/12/20 14:05
 */
@Api(tags = "首頁")
@RestController
@RequestMapping("/index")
public class IndexController {

	@Autowired
	private IMovieIndexModuleService movieIndexModuleService;
	@Autowired
	private IMovieCategoryService movieCategoryService;
	@Autowired
	private IMovieService movieService;
	@Autowired
	private IMovieSearchRecordService movieSearchRecordService;

	@ApiOperation("电影模块")
	@GetMapping("/getMovieModuleList")
	public Result<List<AppMovieModuleVO>> getMovieModuleList() {
		return Result.data(movieIndexModuleService.getMovieModuleList());
	}

	@ApiOperation("分類")
	@GetMapping("/category/tree")
	public Result<List<MovieCategoryNodeVO>> getMovieCategoryTree(@ApiParam("分類類型 0 電影 1 課程") @RequestParam Integer category) {
		return Result.data(movieCategoryService.getMovieCategoryTree(category));
	}

	@ApiOperation("主打影音")
	@GetMapping("/movie/goods")
	public Result<MovieDetailVO> getMovieGoods(@ApiParam("影片分類(一級分類)") @RequestParam Integer categoryType) {
		return Result.data(movieService.getGoodsMovie(categoryType));
	}

	@ApiOperation("推薦電影/課程")
	@GetMapping("/movie/list")
	public Result<PgPage<MovieDetailVO>> getMovieList(@ApiIgnore @LoginUser Long loginUserId, @ApiParam("關鍵詞") @RequestParam(required = false) String keyword,
													  @ApiParam("分類類型 0 電影 1 課程") @RequestParam Integer category,
													  @ApiParam("影片分類(一級分類)") @RequestParam(defaultValue = "1") Integer categoryType,
													  @ApiParam("影片類型(二級分類)") @RequestParam(required = false) Integer movieType, PageDTO pageDTO) {
		if (Func.isNotBlank(keyword)) {
			movieSearchRecordService.saveRecord(loginUserId, keyword);
		}
		return Result.createSuccessData(movieService.getMovieList(keyword, category, categoryType, movieType, pageDTO));
	}

	@ApiOperation("推薦課程")
	@GetMapping("/course/recommend")
	public Result<PgPage<MovieDetailVO>> getCourseRecommend(@ApiParam("推薦 0 熱門 1 最新 2 優惠") @RequestParam Integer recommend, PageDTO pageDTO) {
		return Result.data(movieService.getCourseRecommend(recommend, pageDTO));
	}

	@ApiOperation("付費影片")
	@GetMapping("/movie/pay")
	public Result<List<MovieDetailVO>> getPayMovie() {
		return Result.data(movieService.getPayMovie());
	}
}
