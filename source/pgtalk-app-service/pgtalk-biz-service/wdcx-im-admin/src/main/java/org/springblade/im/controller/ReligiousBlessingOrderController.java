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
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springblade.im.activity.vo.ReligiousBlessingOrderVO;
import org.springblade.im.excel.ReligiousBlessingOrderExcelVo;
import org.springblade.im.service.IReligiousBlessingOrderService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 宗教祈福訂單 控制器
 *
 * @author BladeX
 * @since 2022-01-06
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/religiousblessingorder")
@Api(value = "宗教祈福訂單", tags = "宗教祈福訂單接口")
public class ReligiousBlessingOrderController extends BladeController {

	private final IReligiousBlessingOrderService religiousBlessingOrderService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入religiousBlessingOrder")
	public R<ReligiousBlessingOrder> detail(ReligiousBlessingOrder religiousBlessingOrder) {
		ReligiousBlessingOrder detail = religiousBlessingOrderService.getOne(Condition.getQueryWrapper(religiousBlessingOrder));
		return R.data(detail);
	}

	/**
	 * 分页 宗教祈福訂單
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "宗教祈福訂單", notes = "传入religiousBlessingOrder")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "finishStatus_equal", value = "點燈狀態 0 未點燈 1 部分點燈 2 全部點燈", paramType = "query", dataType = "string"),
	})
	public R<IPage<ReligiousBlessingOrderVO>> list(@ApiIgnore @RequestParam Map<String, Object> religiousBlessingOrder, Query query) {
		IPage<ReligiousBlessingOrderVO> pages = religiousBlessingOrderService.selectReligiousBlessingOrderPage(Condition.getPage(query), religiousBlessingOrder);
		return R.data(pages);
	}


	/**
	 * 新增 宗教祈福訂單
	 */
    @ApiLog("新增 宗教祈福訂單")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入religiousBlessingOrder")
	public R save(@Valid @RequestBody ReligiousBlessingOrder religiousBlessingOrder) {
		return R.status(religiousBlessingOrderService.save(religiousBlessingOrder));
	}

	/**
	 * 修改 宗教祈福訂單
	 */
    @ApiLog("修改 宗教祈福訂單")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入religiousBlessingOrder")
	public R update(@Valid @RequestBody ReligiousBlessingOrder religiousBlessingOrder) {
		return R.status(religiousBlessingOrderService.updateById(religiousBlessingOrder));
	}

	/**
	 * 新增或修改 宗教祈福訂單
	 */
    @ApiLog("新增或修改 宗教祈福訂單")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入religiousBlessingOrder")
	public R submit(@Valid @RequestBody ReligiousBlessingOrder religiousBlessingOrder) {
		return R.status(religiousBlessingOrderService.saveOrUpdate(religiousBlessingOrder));
	}


	/**
	 * 删除 宗教祈福訂單
	 */
    @ApiLog("删除 宗教祈福訂單")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(religiousBlessingOrderService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 宗教祈福訂單
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入religiousBlessingOrder")
    public void export(ReligiousBlessingOrder religiousBlessingOrder, HttpServletResponse response) {
        List<ReligiousBlessingOrderExcelVo> list = religiousBlessingOrderService.exportReligiousBlessingOrder(religiousBlessingOrder);
        ExcelUtil.export(response, "宗教祈福訂單" + DateUtil.time(), "宗教祈福訂單", list, ReligiousBlessingOrderExcelVo.class);
    }

}
