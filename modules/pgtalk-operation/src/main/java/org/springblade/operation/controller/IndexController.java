package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.operation.model.vo.AppModuleVO;
import org.springblade.operation.model.vo.AppQuickFeaturesVO;
import org.springblade.operation.model.vo.ProductCategoryListVO;
import org.springblade.operation.service.IIndexModuleService;
import org.springblade.operation.service.IIndexQuickFeaturesService;
import org.springblade.operation.service.IStoreProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
	private IIndexModuleService iIndexModuleService;

	@Autowired
	private IIndexQuickFeaturesService indexQuickFeaturesService;

	@Autowired
	private IStoreProductCategoryService storeProductCategoryService;

	@ApiOperation("快捷功能")
	@GetMapping("/getQuickFeaturesList")
	public Result<List<AppQuickFeaturesVO>> getQuickFeaturesList() {
		return Result.data(indexQuickFeaturesService.getIndexQuickFeaturesList());
	}

	@ApiOperation("模块列表")
	@GetMapping("/getModelList")
	public Result<List<AppModuleVO>> getModelList(@ApiParam("首頁類型 0 App首頁 1 直播首頁") @RequestParam(defaultValue = "0") Integer indexType) {
		return Result.data(iIndexModuleService.getIndexModelList(indexType));
	}

	@ApiOperation("全部功能")
	@GetMapping("/getIndexQuickFeaturesCategoryList")
	public Result getIndexQuickFeaturesCategoryList() {
		return Result.data(indexQuickFeaturesService.getIndexQuickFeaturesCategoryList());
	}

	@ApiOperation("導航欄商城分類")
	@GetMapping("/storeCategory")
	public Result<PgPage<ProductCategoryListVO>> storeCategory(PageDTO page) {
		return Result.data(storeProductCategoryService.getStoreProductCategoryList(page));
	}

	@ApiOperation("热门商城分類")
	@GetMapping("/hotStoreCategory")
	public Result<List<ProductCategoryListVO>> hotStoreCategory(@RequestParam(defaultValue = "5") Integer limit) {
		return Result.data(storeProductCategoryService.getHotStoreProductCategoryList(limit));
	}
}
