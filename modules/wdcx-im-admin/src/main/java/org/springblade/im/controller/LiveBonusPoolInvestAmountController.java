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
import org.springblade.im.excel.LiveBonusPoolInvestAmountExcelVo;
import org.springblade.im.live.entity.LiveBonusPoolInvestAmount;
import org.springblade.im.live.vo.LiveBonusPoolInvestAmountVO;
import org.springblade.im.service.ILiveBonusPoolInvestAmountService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 獎金池投入數量 控制器
 *
 * @author BladeX
 * @since 2022-11-14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livebonuspoolinvestamount")
@Api(value = "獎金池投入數量", tags = "獎金池投入數量接口")
public class LiveBonusPoolInvestAmountController extends BladeController {

	private final ILiveBonusPoolInvestAmountService liveBonusPoolInvestAmountService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveBonusPoolInvestAmount")
	public R<LiveBonusPoolInvestAmount> detail(LiveBonusPoolInvestAmount liveBonusPoolInvestAmount) {
		LiveBonusPoolInvestAmount detail = liveBonusPoolInvestAmountService.getOne(Condition.getQueryWrapper(liveBonusPoolInvestAmount));
		return R.data(detail);
	}

	/**
	 * 分页 獎金池投入數量
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveBonusPoolInvestAmount")
	public R<IPage<LiveBonusPoolInvestAmount>> list(LiveBonusPoolInvestAmount liveBonusPoolInvestAmount, Query query) {
		IPage<LiveBonusPoolInvestAmount> pages = liveBonusPoolInvestAmountService.page(Condition.getPage(query), Condition.getQueryWrapper(liveBonusPoolInvestAmount).lambda().orderByAsc(LiveBonusPoolInvestAmount::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 獎金池投入數量
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveBonusPoolInvestAmount")
	public R<IPage<LiveBonusPoolInvestAmountVO>> page(LiveBonusPoolInvestAmountVO liveBonusPoolInvestAmount, Query query) {
		IPage<LiveBonusPoolInvestAmountVO> pages = liveBonusPoolInvestAmountService.selectLiveBonusPoolInvestAmountPage(Condition.getPage(query), liveBonusPoolInvestAmount);
		return R.data(pages);
	}

	/**
	 * 新增 獎金池投入數量
	 */
	@CacheEvict(cacheNames = "LiveBonusPoolInvestAmountCache", key = "'list'")
	@ApiLog("新增 獎金池投入數量")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveBonusPoolInvestAmount")
	public R save(@Valid @RequestBody LiveBonusPoolInvestAmount liveBonusPoolInvestAmount) {
		return R.status(liveBonusPoolInvestAmountService.save(liveBonusPoolInvestAmount));
	}

	/**
	 * 修改 獎金池投入數量
	 */
	@CacheEvict(cacheNames = "LiveBonusPoolInvestAmountCache", key = "'list'")
	@ApiLog("修改 獎金池投入數量")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveBonusPoolInvestAmount")
	public R update(@Valid @RequestBody LiveBonusPoolInvestAmount liveBonusPoolInvestAmount) {
		return R.status(liveBonusPoolInvestAmountService.updateById(liveBonusPoolInvestAmount));
	}

	/**
	 * 新增或修改 獎金池投入數量
	 */
	@CacheEvict(cacheNames = "LiveBonusPoolInvestAmountCache", key = "'list'")
	@ApiLog("新增或修改 獎金池投入數量")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveBonusPoolInvestAmount")
	public R submit(@Valid @RequestBody LiveBonusPoolInvestAmount liveBonusPoolInvestAmount) {
		return R.status(liveBonusPoolInvestAmountService.saveOrUpdate(liveBonusPoolInvestAmount));
	}


	/**
	 * 删除 獎金池投入數量
	 */
    @ApiLog("删除 獎金池投入數量")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveBonusPoolInvestAmountService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 獎金池投入數量
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveBonusPoolInvestAmount")
    public void export(LiveBonusPoolInvestAmount liveBonusPoolInvestAmount, HttpServletResponse response) {
        List<LiveBonusPoolInvestAmountExcelVo> list = liveBonusPoolInvestAmountService.exportLiveBonusPoolInvestAmount(liveBonusPoolInvestAmount);
        ExcelUtil.export(response, "獎金池投入數量" + DateUtil.time(), "獎金池投入數量", list, LiveBonusPoolInvestAmountExcelVo.class);
    }

}
