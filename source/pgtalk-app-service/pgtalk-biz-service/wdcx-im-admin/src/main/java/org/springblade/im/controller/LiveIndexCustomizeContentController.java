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

import io.swagger.annotations.*;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.entity.Coupon;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.LiveIndexCustomizeContentExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.LiveIndexCustomizeContent;
import org.springblade.im.live.vo.LiveIndexCustomizeContentVO;
import org.springblade.im.service.ILiveIndexCustomizeContentService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 直播首頁自定義內容 控制器
 *
 * @author BladeX
 * @since 2022-03-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveindexcustomizecontent")
@Api(value = "直播首頁自定義內容", tags = "直播首頁自定義內容接口")
public class LiveIndexCustomizeContentController extends BladeController {

	private final ILiveIndexCustomizeContentService liveIndexCustomizeContentService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveIndexCustomizeContent")
	public R<LiveIndexCustomizeContent> detail(LiveIndexCustomizeContent liveIndexCustomizeContent) {
		LiveIndexCustomizeContent detail = liveIndexCustomizeContentService.getOne(Condition.getQueryWrapper(liveIndexCustomizeContent));
		return R.data(detail);
	}

	/**
	 * 分页 直播首頁自定義內容
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveIndexCustomizeContent")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "anchorId_equal", value = "主播id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
	})
	public R<IPage<LiveIndexCustomizeContent>> list(@RequestParam Map<String, Object> liveIndexCustomizeContent, Query query) {
		IPage<LiveIndexCustomizeContent> pages = liveIndexCustomizeContentService.page(Condition.getPage(query),
			Condition
				.getQueryWrapper(liveIndexCustomizeContent, LiveIndexCustomizeContent.class)
				.lambda().orderByAsc(LiveIndexCustomizeContent::getSort)
				.orderByDesc(LiveIndexCustomizeContent::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播首頁自定義內容
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveIndexCustomizeContent")
	public R<IPage<LiveIndexCustomizeContentVO>> page(LiveIndexCustomizeContentVO liveIndexCustomizeContent, Query query) {
		IPage<LiveIndexCustomizeContentVO> pages = liveIndexCustomizeContentService.selectLiveIndexCustomizeContentPage(Condition.getPage(query), liveIndexCustomizeContent);
		return R.data(pages);
	}

	/**
	 * 新增 直播首頁自定義內容
	 */
    @ApiLog("新增 直播首頁自定義內容")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveIndexCustomizeContent")
	public R save(@Valid @RequestBody LiveIndexCustomizeContent liveIndexCustomizeContent) {
		return R.status(liveIndexCustomizeContentService.save(liveIndexCustomizeContent));
	}

	/**
	 * 修改 直播首頁自定義內容
	 */
    @ApiLog("修改 直播首頁自定義內容")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveIndexCustomizeContent")
	public R update(@Valid @RequestBody LiveIndexCustomizeContent liveIndexCustomizeContent) {
		return R.status(liveIndexCustomizeContentService.updateById(liveIndexCustomizeContent));
	}

	/**
	 * 新增或修改 直播首頁自定義內容
	 */
    @ApiLog("新增或修改 直播首頁自定義內容")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveIndexCustomizeContent")
	public R submit(@Valid @RequestBody LiveIndexCustomizeContent liveIndexCustomizeContent) {
    	if (liveIndexCustomizeContent.getId() == null){
			liveIndexCustomizeContent.setCreateTime(LocalDateTime.now());
			liveIndexCustomizeContent.setUpdateTime(LocalDateTime.now());
			liveIndexCustomizeContent.setOperator(AuthUtil.getUserName());
		}else {
			liveIndexCustomizeContent.setUpdateTime(LocalDateTime.now());
			liveIndexCustomizeContent.setOperator(AuthUtil.getUserName());
		}
		return R.status(liveIndexCustomizeContentService.saveOrUpdate(liveIndexCustomizeContent));
	}


	/**
	 * 删除 直播首頁自定義內容
	 */
    @ApiLog("删除 直播首頁自定義內容")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveIndexCustomizeContentService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播首頁自定義內容
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveIndexCustomizeContent")
    public void export(LiveIndexCustomizeContent liveIndexCustomizeContent, HttpServletResponse response) {
        List<LiveIndexCustomizeContentExcelVo> list = liveIndexCustomizeContentService.exportLiveIndexCustomizeContent(liveIndexCustomizeContent);
        ExcelUtil.export(response, "直播首頁自定義內容" + DateUtil.time(), "直播首頁自定義內容", list, LiveIndexCustomizeContentExcelVo.class);
    }

}
