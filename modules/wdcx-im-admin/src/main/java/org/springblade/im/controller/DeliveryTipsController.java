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
import org.springblade.im.excel.DeliveryTipsExcelVo;
import org.springblade.im.service.IDeliveryTipsService;
import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.vo.DeliveryTipsVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 外送小费 控制器
 *
 * @author BladeX
 * @since 2021-09-23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/deliverytips")
@Api(value = "外送小费", tags = "外送小费接口")
public class DeliveryTipsController extends BladeController {

	private final IDeliveryTipsService deliveryTipsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入deliveryTips")
	public R<DeliveryTips> detail(DeliveryTips deliveryTips) {
		DeliveryTips detail = deliveryTipsService.getOne(Condition.getQueryWrapper(deliveryTips));
		return R.data(detail);
	}

	/**
	 * 分页 外送小费
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "外送小费列表", notes = "传入deliveryTips")
	public R<IPage<DeliveryTips>> list(@ApiIgnore @RequestParam Map<String, Object> deliveryTips, Query query) {
		IPage<DeliveryTips> pages = deliveryTipsService.page(Condition.getPage(query), Condition.getQueryWrapper(deliveryTips, DeliveryTips.class).lambda().orderByDesc(DeliveryTips::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 外送小费
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入deliveryTips")
	public R<IPage<DeliveryTipsVO>> page(DeliveryTipsVO deliveryTips, Query query) {
		IPage<DeliveryTipsVO> pages = deliveryTipsService.selectDeliveryTipsPage(Condition.getPage(query), deliveryTips);
		return R.data(pages);
	}

	/**
	 * 新增 外送小费
	 */
    @ApiLog("新增 外送小费")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入deliveryTips")
	public R save(@Valid @RequestBody DeliveryTips deliveryTips) {
		return R.status(deliveryTipsService.save(deliveryTips));
	}

	/**
	 * 修改 外送小费
	 */
    @ApiLog("修改 外送小费")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入deliveryTips")
	public R update(@Valid @RequestBody DeliveryTips deliveryTips) {
		return R.status(deliveryTipsService.updateById(deliveryTips));
	}

	/**
	 * 新增或修改 外送小费
	 */
    @ApiLog("新增或修改 外送小费")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入deliveryTips")
	public R submit(@Valid @RequestBody DeliveryTips deliveryTips) {
		return R.status(deliveryTipsService.saveOrUpdate(deliveryTips));
	}


	/**
	 * 删除 外送小费
	 */
    @ApiLog("删除 外送小费")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(deliveryTipsService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 外送小费
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入deliveryTips")
    public void export(DeliveryTips deliveryTips, HttpServletResponse response) {
        List<DeliveryTipsExcelVo> list = deliveryTipsService.exportDeliveryTips(deliveryTips);
        ExcelUtil.export(response, "外送小费" + DateUtil.time(), "外送小费", list, DeliveryTipsExcelVo.class);
    }

}
