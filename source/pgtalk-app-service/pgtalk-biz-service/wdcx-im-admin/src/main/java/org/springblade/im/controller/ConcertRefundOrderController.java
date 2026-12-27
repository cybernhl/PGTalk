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
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.ConcertRefundOrderExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.activity.entity.ConcertRefundOrder;
import org.springblade.im.activity.vo.ConcertRefundOrderVO;
import org.springblade.im.service.IConcertRefundOrderService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 演唱會退票記錄 控制器
 *
 * @author BladeX
 * @since 2022-03-23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/concertrefundorder")
@Api(value = "演唱會退票記錄", tags = "演唱會退票記錄接口")
public class ConcertRefundOrderController extends BladeController {

	private final IConcertRefundOrderService concertRefundOrderService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入concertRefundOrder")
	public R<ConcertRefundOrder> detail(ConcertRefundOrder concertRefundOrder) {
		ConcertRefundOrder detail = concertRefundOrderService.getOne(Condition.getQueryWrapper(concertRefundOrder));
		return R.data(detail);
	}

	/**
	 * 分页 演唱會退票記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入concertRefundOrder")
	public R<IPage<ConcertRefundOrderVO>> list(ConcertRefundOrderVO concertRefundOrder, Query query) {
		IPage<ConcertRefundOrderVO> pages = concertRefundOrderService.selectConcertRefundOrderPage(Condition.getPage(query), concertRefundOrder);
		return R.data(pages);
	}

	/**
	 * 自定义分页 演唱會退票記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入concertRefundOrder")
	public R<IPage<ConcertRefundOrderVO>> page(ConcertRefundOrderVO concertRefundOrder, Query query) {
		IPage<ConcertRefundOrderVO> pages = concertRefundOrderService.selectConcertRefundOrderPage(Condition.getPage(query), concertRefundOrder);
		return R.data(pages);
	}

	/**
	 * 新增 演唱會退票記錄
	 */
    @ApiLog("新增 演唱會退票記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入concertRefundOrder")
	public R save(@Valid @RequestBody ConcertRefundOrder concertRefundOrder) {
		return R.status(concertRefundOrderService.save(concertRefundOrder));
	}

	/**
	 * 修改 演唱會退票記錄
	 */
    @ApiLog("修改 演唱會退票記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入concertRefundOrder")
	public R update(@Valid @RequestBody ConcertRefundOrder concertRefundOrder) {
		return R.status(concertRefundOrderService.updateById(concertRefundOrder));
	}

	/**
	 * 新增或修改 演唱會退票記錄
	 */
    @ApiLog("新增或修改 演唱會退票記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入concertRefundOrder")
	public R submit(@Valid @RequestBody ConcertRefundOrder concertRefundOrder) {
		return R.status(concertRefundOrderService.saveOrUpdate(concertRefundOrder));
	}


	/**
	 * 删除 演唱會退票記錄
	 */
    @ApiLog("删除 演唱會退票記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(concertRefundOrderService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 演唱會退票記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入concertRefundOrder")
    public void export(ConcertRefundOrder concertRefundOrder, HttpServletResponse response) {
        List<ConcertRefundOrderExcelVo> list = concertRefundOrderService.exportConcertRefundOrder(concertRefundOrder);
        ExcelUtil.export(response, "演唱會退票記錄" + DateUtil.time(), "演唱會退票記錄", list, ConcertRefundOrderExcelVo.class);
    }

}
