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
import org.springblade.im.excel.DiamondPurchaseRecordExcelVo;
import org.springblade.im.finance.dto.DiamondPurchaseRecordDTO;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.vo.DiamondPurchaseRecordVO;
import org.springblade.im.service.IDiamondPurchaseRecordService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 购买钻石记录 控制器
 *
 * @author BladeX
 * @since 2021-06-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/diamondpurchaserecord")
@Api(value = "购买钻石记录", tags = "购买钻石记录接口")
public class DiamondPurchaseRecordController extends BladeController {

	private final IDiamondPurchaseRecordService diamondPurchaseRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入diamondPurchaseRecord")
	public R<DiamondPurchaseRecord> detail(DiamondPurchaseRecordDTO diamondPurchaseRecordDTO) {
		DiamondPurchaseRecord detail = diamondPurchaseRecordService.getOne(Condition.getQueryWrapper(diamondPurchaseRecordDTO));
		return R.data(detail);
	}

	/**
	 * 分页 购买钻石记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入diamondPurchaseRecord")
	public R<IPage<DiamondPurchaseRecord>> list(DiamondPurchaseRecordDTO diamondPurchaseRecordDTO, Query query) {
		IPage<DiamondPurchaseRecord> pages = diamondPurchaseRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(diamondPurchaseRecordDTO));
		return R.data(pages);
	}

	/**
	 * 自定义分页 购买钻石记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入diamondPurchaseRecord")
	public R<IPage<DiamondPurchaseRecordVO>> page(DiamondPurchaseRecordDTO diamondPurchaseRecord, Query query) throws Exception {
		IPage<DiamondPurchaseRecordVO> pages = diamondPurchaseRecordService.selectDiamondPurchaseRecordPage(Condition.getPage(query), diamondPurchaseRecord);
		return R.data(pages);
	}

	/**
	 * 新增 购买钻石记录
	 */
	@ApiLog("新增 购买钻石记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入diamondPurchaseRecord")
	public R save(@Valid @RequestBody DiamondPurchaseRecord diamondPurchaseRecord) {
		return R.status(diamondPurchaseRecordService.save(diamondPurchaseRecord));
	}

	/**
	 * 修改 购买钻石记录
	 */
	@ApiLog("修改 购买钻石记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入diamondPurchaseRecord")
	public R update(@Valid @RequestBody DiamondPurchaseRecord diamondPurchaseRecord) {
		return R.status(diamondPurchaseRecordService.updateById(diamondPurchaseRecord));
	}

	/**
	 * 新增或修改 购买钻石记录
	 */
	@ApiLog("新增或修改 购买钻石记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入diamondPurchaseRecord")
	public R submit(@Valid @RequestBody DiamondPurchaseRecord diamondPurchaseRecord) {
		return R.status(diamondPurchaseRecordService.saveOrUpdate(diamondPurchaseRecord));
	}


	/**
	 * 删除 购买钻石记录
	 */
	@ApiLog("删除 购买钻石记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(diamondPurchaseRecordService.removeByIds(Func.toLongList(ids)));
	}


	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出鑽石購買記錄列表", notes = "传入walletHistory")
	public void export(DiamondPurchaseRecordDTO diamondPurchaseRecordDTO, HttpServletResponse response) throws Exception {
		List<DiamondPurchaseRecordExcelVo> list = diamondPurchaseRecordService.exportDiamondPurchaseRecord(diamondPurchaseRecordDTO);
		ExcelUtil.export(response, "鑽石購買記錄" + DateUtil.time(), "鑽石購買記錄", list, DiamondPurchaseRecordExcelVo.class);
	}


	/**
	 * 鑽石訂單審核
	 */
	@ApiLog("鑽石訂單審核")
	@PostMapping("/reviewOrder")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "鑽石訂單審核", notes = "传入diamondPurchaseRecord")
	public R reviewOrder(@Valid @RequestBody DiamondPurchaseRecord diamondPurchaseRecord) {
		return diamondPurchaseRecordService.reviewOrder(diamondPurchaseRecord);
	}
}
