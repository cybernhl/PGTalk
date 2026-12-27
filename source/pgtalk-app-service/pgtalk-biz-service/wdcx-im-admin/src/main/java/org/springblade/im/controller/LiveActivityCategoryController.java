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
package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveActivityCategoryExcelVo;
import org.springblade.im.live.entity.LiveActivityCategory;
import org.springblade.im.live.vo.LiveActivityCategoryVO;
import org.springblade.im.service.ILiveActivityAdvertService;
import org.springblade.im.service.ILiveActivityCategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播活動分類 控制器
 *
 * @author BladeX
 * @since 2022-12-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveactivitycategory")
@Api(value = "直播活動分類", tags = "直播活動分類接口")
public class LiveActivityCategoryController extends BladeController {

	private final ILiveActivityCategoryService liveActivityCategoryService;
	private final ILiveActivityAdvertService liveActivityAdvertService;


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveActivityCategory")
	public R<LiveActivityCategory> detail(LiveActivityCategory liveActivityCategory) {
		LiveActivityCategory detail = liveActivityCategoryService.getOne(Condition.getQueryWrapper(liveActivityCategory));
		return R.data(detail);
	}

	/**
	 * 分页 直播活動分類
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播活動分類", notes = "传入liveActivityCategory")
	public R<IPage<LiveActivityCategory>> list(@ApiIgnore @RequestParam Map<String, Object> liveActivityCategory, Query query) {
		IPage<LiveActivityCategory> pages = liveActivityCategoryService.page(Condition.getPage(query), Condition.getQueryWrapper(liveActivityCategory, LiveActivityCategory.class));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播活動分類
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveActivityCategory")
	public R<IPage<LiveActivityCategoryVO>> page(LiveActivityCategoryVO liveActivityCategory, Query query) {
		IPage<LiveActivityCategoryVO> pages = liveActivityCategoryService.selectLiveActivityCategoryPage(Condition.getPage(query), liveActivityCategory);
		return R.data(pages);
	}

	/**
	 * 新增 直播活動分類
	 */
	@CacheEvict(cacheNames = "LiveActivityCategoryCache", key = "'enable'")
    @ApiLog("新增 直播活動分類")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveActivityCategory")
	public R save(@Valid @RequestBody LiveActivityCategory liveActivityCategory) {
		return R.status(liveActivityCategoryService.save(liveActivityCategory));
	}

	/**
	 * 修改 直播活動分類
	 */
	@CacheEvict(cacheNames = "LiveActivityCategoryCache", key = "'enable'")
    @ApiLog("修改 直播活動分類")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveActivityCategory")
	public R update(@Valid @RequestBody LiveActivityCategory liveActivityCategory) {
		return R.status(liveActivityCategoryService.updateById(liveActivityCategory));
	}

	/**
	 * 新增或修改 直播活動分類
	 */
	@CacheEvict(cacheNames = "LiveActivityCategoryCache", key = "'enable'")
    @ApiLog("新增或修改 直播活動分類")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveActivityCategory")
	public R submit(@Valid @RequestBody LiveActivityCategory liveActivityCategory) {
		return R.status(liveActivityCategoryService.saveOrUpdate(liveActivityCategory));
	}


	/**
	 * 删除 直播活動分類
	 */
	@CacheEvict(cacheNames = "LiveActivityCategoryCache", key = "'enable'")
    @ApiLog("删除 直播活動分類")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveActivityCategoryService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播活動分類
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveActivityCategory")
    public void export(LiveActivityCategory liveActivityCategory, HttpServletResponse response) {
        List<LiveActivityCategoryExcelVo> list = liveActivityCategoryService.exportLiveActivityCategory(liveActivityCategory);
        ExcelUtil.export(response, "直播活動分類" + DateUtil.time(), "直播活動分類", list, LiveActivityCategoryExcelVo.class);
    }

	/**
	 * 校驗是否有使用分类
	 */
	@GetMapping("/check")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "校驗是否有使用分类")
	public R check(@ApiParam(value = "ID", required = true) @RequestParam Long id) {
		return R.data(liveActivityAdvertService.existCategoryAdvert(id));
	}
}
