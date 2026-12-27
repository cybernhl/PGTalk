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
import org.springblade.im.excel.OfficialStarExcelVo;
import org.springblade.im.feed.entity.OfficialStar;
import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.OfficialStarVO;
import org.springblade.im.service.IOfficialStarService;
import org.springblade.im.service.IRecommendUserService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 官方標識 控制器
 *
 * @author BladeX
 * @since 2022-12-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/officialstar")
@Api(value = "官方標識", tags = "官方標識接口")
public class OfficialStarController extends BladeController {

	private final IOfficialStarService officialStarService;

	private final IRecommendUserService recommendUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入officialStar")
	public R<OfficialStar> detail(OfficialStar officialStar) {
		OfficialStar detail = officialStarService.getOne(Condition.getQueryWrapper(officialStar));
		return R.data(detail);
	}

	/**
	 * 分页 官方標識
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "官方標識", notes = "传入officialStar")
	public R<IPage<OfficialStar>> list(@ApiIgnore @RequestParam Map<String, Object> officialStar, Query query) {
		IPage<OfficialStar> pages = officialStarService.page(Condition.getPage(query), Condition.getQueryWrapper(officialStar, OfficialStar.class));
		return R.data(pages);
	}

	/**
	 * 自定义分页 官方標識
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入officialStar")
	public R<IPage<OfficialStarVO>> page(OfficialStarVO officialStar, Query query) {
		IPage<OfficialStarVO> pages = officialStarService.selectOfficialStarPage(Condition.getPage(query), officialStar);
		return R.data(pages);
	}

	/**
	 * 新增 官方標識
	 */
	@CacheEvict(cacheNames = "OfficialStarCache", key = "'enable'")
    @ApiLog("新增 官方標識")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入officialStar")
	public R save(@Valid @RequestBody OfficialStar officialStar) {
		return R.status(officialStarService.save(officialStar));
	}

	/**
	 * 修改 官方標識
	 */
	@CacheEvict(cacheNames = "OfficialStarCache", key = "'enable'")
    @ApiLog("修改 官方標識")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入officialStar")
	public R update(@Valid @RequestBody OfficialStar officialStar) {
		return R.status(officialStarService.updateById(officialStar));
	}

	/**
	 * 新增或修改 官方標識
	 */
	@CacheEvict(cacheNames = "OfficialStarCache", key = "'enable'")
    @ApiLog("新增或修改 官方標識")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入officialStar")
	public R submit(@Valid @RequestBody OfficialStar officialStar) {
		return R.status(officialStarService.saveOrUpdate(officialStar));
	}


	/**
	 * 删除 官方標識
	 */
    @ApiLog("删除 官方標識")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(officialStarService.removeOfficialStar(Func.toLong(ids)));
	}


    /**
     * 导出 官方標識
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入officialStar")
    public void export(OfficialStar officialStar, HttpServletResponse response) {
        List<OfficialStarExcelVo> list = officialStarService.exportOfficialStar(officialStar);
        ExcelUtil.export(response, "官方標識" + DateUtil.time(), "官方標識", list, OfficialStarExcelVo.class);
    }


	/**
	 * 校驗是否有使用官方標識
	 */
	@GetMapping("/check")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "校驗是否有使用官方標識")
	public R check(@ApiParam(value = "ID", required = true) @RequestParam Long id) {
		return R.data(recommendUserService.lambdaQuery().eq(RecommendUser::getIsOfficialStar, id).last("Limit 1").count() > 0);
	}
}
