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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.excel.BusinessCategoryExcelVo;
import org.springblade.im.service.IBusinessCategoryService;
import org.springblade.im.user.entity.BusinessCategory;
import org.springblade.im.user.vo.BusinessCategoryVO;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 *  商家分類表控制層
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/businessCategory")
@Api(value = "商家分類表", tags = "商家分類表接口")
public class BusinessCategoryController extends BladeController {

	private final IBusinessCategoryService businessCategoryService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入businessCategory")
	public R<BusinessCategory> detail(BusinessCategory businessCategory) {
		BusinessCategory detail = businessCategoryService.getOne(Condition.getQueryWrapper(businessCategory));
		return R.data(detail);
	}

	/**
	 * 分页 商家分類表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "cateName_equal", value = "分類名稱", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "商家分類表", notes = "传入businessCategory")
	public R<IPage<BusinessCategory>> list(@RequestParam Map<String, Object> businessCategory, Query query) {
		IPage<BusinessCategory> pages = businessCategoryService
			.page(Condition.getPage(query), Condition.getQueryWrapper(businessCategory,BusinessCategory.class).lambda()
				.eq(BusinessCategory::getIsDeleted,0).orderByAsc(BusinessCategory::getSort).orderByDesc(BusinessCategory::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 首頁快捷功能分類表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入indexQuickFeatures")
	public R<IPage<BusinessCategoryVO>> page(BusinessCategoryVO businessCategory, Query query) {
		IPage<BusinessCategoryVO> pages = businessCategoryService.selectBusinessCategoryPage(Condition.getPage(query), businessCategory);
		return R.data(pages);
	}

	/**
	 * 新增 商家分類表
	 */
	@CacheEvict(cacheNames = "BusinessCategoryCache", key = "'list'")
	@ApiLog("新增 商家分類表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入businessCategory")
	public R save(@Valid @RequestBody BusinessCategory businessCategory) {
		return R.status(businessCategoryService.save(businessCategory));
	}

	/**
	 * 修改 商家分類表
	 */
	@CacheEvict(cacheNames = "BusinessCategoryCache", key = "'list'")
	@ApiLog("修改 商家分類表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入businessCategory")
	public R update(@Valid @RequestBody BusinessCategory businessCategory) {
		return R.status(businessCategoryService.updateById(businessCategory));
	}

	/**
	 * 新增或修改 商家分類表
	 */
	@CacheEvict(cacheNames = "BusinessCategoryCache", key = "'list'")
	@ApiLog("新增或修改 商家分類表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入businessCategory")
	public R submit(@Valid @RequestBody BusinessCategory businessCategory) {
		businessCategory.setOperator(AuthUtil.getUserName());
		return R.status(businessCategoryService.saveOrUpdate(businessCategory));
	}

	/**
	 * 删除 商家分類表
	 */
	@CacheEvict(cacheNames = "BusinessCategoryCache", key = "'list'")
	@ApiLog("删除 商家分類表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入id")
	public R remove(@ApiParam(value = "主键", required = true) @RequestParam String id) {
		return R.status(businessCategoryService.lambdaUpdate().eq(BusinessCategory::getId,id).set(BusinessCategory::getIsDeleted,1).update());
	}

	/**
	 * 导出 商家分類表
	 */
	@GetMapping("/export")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "导出", notes = "传入indexQuickFeatures")
	public void export(BusinessCategory businessCategory, HttpServletResponse response) {
		List<BusinessCategoryExcelVo> list = businessCategoryService.exportBusinessCategory(businessCategory);
		ExcelUtil.export(response, "商家分類表" + DateUtil.time(), "商家分類表", list, BusinessCategoryExcelVo.class);
	}
}
