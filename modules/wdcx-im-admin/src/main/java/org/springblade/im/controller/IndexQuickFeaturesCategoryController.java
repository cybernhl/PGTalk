package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.IndexQuickFeaturesCategoryExcelVo;
import org.springblade.im.excel.IndexQuickFeaturesExcelVo;
import org.springblade.im.operation.entity.IndexQuickFeatures;
import org.springblade.im.operation.entity.IndexQuickFeaturesCategory;
import org.springblade.im.operation.vo.IndexQuickFeaturesCategoryVO;
import org.springblade.im.operation.vo.IndexQuickFeaturesVO;
import org.springblade.im.service.IIndexQuickFeaturesCategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 首頁快捷功能分類表 控制器
 *
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/indexquickfeaturescategory")
@Api(value = "首頁快捷功能分類表", tags = "首頁快捷功能分類表接口")
public class IndexQuickFeaturesCategoryController extends BladeController {

	private final IIndexQuickFeaturesCategoryService indexQuickFeaturesCategoryService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入indexQuickFeatures")
	public R<IndexQuickFeaturesCategory> detail(IndexQuickFeaturesCategory indexQuickFeaturesCategory) {
		IndexQuickFeaturesCategory detail = indexQuickFeaturesCategoryService.getOne(Condition.getQueryWrapper(indexQuickFeaturesCategory));
		return R.data(detail);
	}

	/**
	 * 分页 首頁快捷功能分類表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "cateName_equal", value = "分類名稱", paramType = "query", dataType = "int"),
	})
	@ApiOperation(value = "快捷功能分類", notes = "传入indexQuickFeatures")
	public R<IPage<IndexQuickFeaturesCategory>> list(@RequestParam Map<String, Object>indexQuickFeaturesCategory, Query query) {
		IPage<IndexQuickFeaturesCategory> pages = indexQuickFeaturesCategoryService
			.page(Condition.getPage(query), Condition.getQueryWrapper(indexQuickFeaturesCategory,IndexQuickFeaturesCategory.class).lambda()
				.orderByAsc(IndexQuickFeaturesCategory::getSort).orderByDesc(IndexQuickFeaturesCategory::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 首頁快捷功能分類表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入indexQuickFeatures")
	public R<IPage<IndexQuickFeaturesCategoryVO>> page(IndexQuickFeaturesCategoryVO indexQuickFeaturesCategory, Query query) {
		IPage<IndexQuickFeaturesCategoryVO> pages = indexQuickFeaturesCategoryService.selectIndexQuickFeaturesCategoryPage(Condition.getPage(query), indexQuickFeaturesCategory);
		return R.data(pages);
	}

	/**
	 * 新增 首頁快捷功能分類表
	 */
	@CacheEvict(cacheNames = "IndexQuickFeaturesCategoryCache", key = "#indexQuickFeaturesCategory.id")
	@ApiLog("新增 首頁快捷功能分類表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入indexQuickFeatures")
	public R save(@Valid @RequestBody IndexQuickFeaturesCategory indexQuickFeaturesCategory) {
		return R.status(indexQuickFeaturesCategoryService.save(indexQuickFeaturesCategory));
	}

	/**
	 * 修改 首頁快捷功能分類表
	 */
	@CacheEvict(cacheNames = "IndexQuickFeaturesCategoryCache", key = "#indexQuickFeaturesCategory.id")
	@ApiLog("修改 首頁快捷功能分類表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入indexQuickFeatures")
	public R update(@Valid @RequestBody IndexQuickFeaturesCategory indexQuickFeaturesCategory) {
		return R.status(indexQuickFeaturesCategoryService.updateById(indexQuickFeaturesCategory));
	}

	/**
	 * 新增或修改 首頁快捷功能分類表
	 */
	@CacheEvict(cacheNames = "IndexQuickFeaturesCategoryCache", key = "#indexQuickFeaturesCategory.id")
	@ApiLog("新增或修改 首頁快捷功能分類表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入indexQuickFeatures")
	public R submit(@Valid @RequestBody IndexQuickFeaturesCategory indexQuickFeaturesCategory) {
		return R.status(indexQuickFeaturesCategoryService.saveOrUpdate(indexQuickFeaturesCategory));
	}


	/**
	 * 删除 首頁快捷功能分類表
	 */
	@CacheEvict(cacheNames = "IndexQuickFeaturesCategoryCache", key = "#id")
	@ApiLog("删除 首頁快捷功能分類表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
		public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String id) {
		return R.status(indexQuickFeaturesCategoryService.removeById(Func.toLong(id)));
	}


	/**
	 * 导出 首頁快捷功能分類表
	 */
	@GetMapping("/export")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出", notes = "传入indexQuickFeatures")
	public void export(IndexQuickFeaturesCategory indexQuickFeaturesCategory, HttpServletResponse response) {
		List<IndexQuickFeaturesCategoryExcelVo> list = indexQuickFeaturesCategoryService.exportIndexQuickFeaturesCategory(indexQuickFeaturesCategory);
		ExcelUtil.export(response, "首頁快捷功能分類表" + DateUtil.time(), "首頁快捷功能分類表", list, IndexQuickFeaturesCategoryExcelVo.class);
	}
}
