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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveModelExcelVo;
import org.springblade.im.live.entity.LiveModel;
import org.springblade.im.live.vo.LiveModelVO;
import org.springblade.im.service.ILiveModelService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 直播內容配置 控制器
 *
 * @author BladeX
 * @since 2022-03-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livemodel")
@Api(value = "直播內容配置", tags = "直播內容配置接口")
public class LiveModelController extends BladeController {

	private final ILiveModelService liveModelService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveModel")
	public R<LiveModel> detail(LiveModel liveModel) {
		LiveModel detail = liveModelService.getOne(Condition.getQueryWrapper(liveModel));
		return R.data(detail);
	}

	/**
	 * 分页 直播內容配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveModel")
	public R<IPage<LiveModel>> list(LiveModel liveModel, Query query) {
		IPage<LiveModel> pages = liveModelService.page(Condition.getPage(query), Condition.getQueryWrapper(liveModel));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播內容配置
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveModel")
	public R<IPage<LiveModelVO>> page(LiveModelVO liveModel, Query query) {
		IPage<LiveModelVO> pages = liveModelService.selectLiveModelPage(Condition.getPage(query), liveModel);
		return R.data(pages);
	}

	/**
	 * 新增 直播內容配置
	 */
    @ApiLog("新增 直播內容配置")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveModel")
	public R save(@Valid @RequestBody LiveModel liveModel) {
		return R.status(liveModelService.save(liveModel));
	}

	/**
	 * 修改 直播內容配置
	 */
	@CacheEvict(cacheNames = "LiveModelCache", key = "#liveModel.modelType")
    @ApiLog("修改 直播內容配置")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveModel")
	public R update(@Valid @RequestBody LiveModel liveModel) {
		return R.status(liveModelService.updateById(liveModel));
	}

	/**
	 * 新增或修改 直播內容配置
	 */
	@CacheEvict(cacheNames = "LiveModelCache", key = "#liveModel.modelType")
    @ApiLog("新增或修改 直播內容配置")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveModel")
	public R submit(@Valid @RequestBody LiveModel liveModel) {
		if (liveModel.getId() == null){
			liveModel.setCreateTime(LocalDateTime.now());
			liveModel.setUpdateTime(LocalDateTime.now());
			liveModel.setOperator(AuthUtil.getUserName());
		}else {
			liveModel.setUpdateTime(LocalDateTime.now());
			liveModel.setOperator(AuthUtil.getUserName());
		}
		return R.status(liveModelService.saveOrUpdate(liveModel));
	}


	/**
	 * 删除 直播內容配置
	 */
    @ApiLog("删除 直播內容配置")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveModelService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播內容配置
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveModel")
    public void export(LiveModel liveModel, HttpServletResponse response) {
        List<LiveModelExcelVo> list = liveModelService.exportLiveModel(liveModel);
        ExcelUtil.export(response, "直播內容配置" + DateUtil.time(), "直播內容配置", list, LiveModelExcelVo.class);
    }

}
