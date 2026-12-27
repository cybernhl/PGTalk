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
import org.springblade.im.excel.LiveBonusPoolExcelVo;
import org.springblade.im.live.entity.LiveBonusPool;
import org.springblade.im.live.vo.LiveBonusPoolVO;
import org.springblade.im.service.ILiveBonusPoolService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 直播獎金池 控制器
 *
 * @author BladeX
 * @since 2022-11-14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livebonuspool")
@Api(value = "直播獎金池", tags = "直播獎金池接口")
public class LiveBonusPoolController extends BladeController {

	private final ILiveBonusPoolService liveBonusPoolService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveBonusPool")
	public R<LiveBonusPool> detail(LiveBonusPool liveBonusPool) {
		LiveBonusPool detail = liveBonusPoolService.getOne(Condition.getQueryWrapper(liveBonusPool));
		return R.data(detail);
	}

	/**
	 * 分页 直播獎金池
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveBonusPool")
	public R<IPage<LiveBonusPool>> list(LiveBonusPool liveBonusPool, Query query) {
		IPage<LiveBonusPool> pages = liveBonusPoolService.page(Condition.getPage(query), Condition.getQueryWrapper(liveBonusPool));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播獎金池
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveBonusPool")
	public R<IPage<LiveBonusPoolVO>> page(LiveBonusPoolVO liveBonusPool, Query query) {
		IPage<LiveBonusPoolVO> pages = liveBonusPoolService.selectLiveBonusPoolPage(Condition.getPage(query), liveBonusPool);
		return R.data(pages);
	}

	/**
	 * 新增 直播獎金池
	 */
	@CacheEvict(cacheNames = "LiveBonusPoolCache", key = "'enable'")
    @ApiLog("新增 直播獎金池")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveBonusPool")
	public R save(@Valid @RequestBody LiveBonusPool liveBonusPool) {
		return R.status(liveBonusPoolService.save(liveBonusPool));
	}

	/**
	 * 修改 直播獎金池
	 */
	@CacheEvict(cacheNames = "LiveBonusPoolCache", key = "'enable'")
    @ApiLog("修改 直播獎金池")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveBonusPool")
	public R update(@Valid @RequestBody LiveBonusPool liveBonusPool) {
		return R.status(liveBonusPoolService.updateById(liveBonusPool));
	}

	/**
	 * 新增或修改 直播獎金池
	 */
	@CacheEvict(cacheNames = "LiveBonusPoolCache", key = "'enable'")
	@ApiLog("新增或修改 直播獎金池")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveBonusPool")
	public R submit(@Valid @RequestBody LiveBonusPool liveBonusPool) {
		return R.status(liveBonusPoolService.saveOrUpdate(liveBonusPool));
	}


	/**
	 * 删除 直播獎金池
	 */
    @ApiLog("删除 直播獎金池")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveBonusPoolService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播獎金池
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveBonusPool")
    public void export(LiveBonusPool liveBonusPool, HttpServletResponse response) {
        List<LiveBonusPoolExcelVo> list = liveBonusPoolService.exportLiveBonusPool(liveBonusPool);
        ExcelUtil.export(response, "直播獎金池" + DateUtil.time(), "直播獎金池", list, LiveBonusPoolExcelVo.class);
    }

	/**
	 * 重置直播獎金池
	 */
	@ApiLog("重置直播獎金池")
	@PostMapping("/reset")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "重置獎金池", notes = "传入id")
	public R reset(@RequestParam Long id) {
		return R.status(liveBonusPoolService.resetLiveBonusPoolMoney(id));
	}

}
