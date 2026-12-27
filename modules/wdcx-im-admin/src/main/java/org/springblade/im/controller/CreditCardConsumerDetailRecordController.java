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
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.vo.CreditCardConsumerDetailRecordVO;
import org.springblade.im.excel.CreditCardConsumerDetailRecordExcelVo;
import org.springblade.im.service.ICreditCardConsumerDetailRecordService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * 信用卡消费记录明细 控制器
 *
 * @author BladeX
 * @since 2021-09-06
 */
@RestController
@AllArgsConstructor
@RequestMapping("/creditcardconsumerdetailrecord")
@Api(value = "信用卡消费记录明细", tags = "信用卡消费记录明细接口")
public class CreditCardConsumerDetailRecordController extends BladeController {

	private final ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入creditCardConsumerDetailRecord")
	public R<CreditCardConsumerDetailRecord> detail(CreditCardConsumerDetailRecord creditCardConsumerDetailRecord) {
		CreditCardConsumerDetailRecord detail = creditCardConsumerDetailRecordService.getOne(Condition.getQueryWrapper(creditCardConsumerDetailRecord));
		return R.data(detail);
	}

	/**
	 * 分页 信用卡消费记录明细
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入creditCardConsumerDetailRecord")
	public R<IPage<CreditCardConsumerDetailRecord>> list(CreditCardConsumerDetailRecord creditCardConsumerDetailRecord, Query query) {
		IPage<CreditCardConsumerDetailRecord> pages = creditCardConsumerDetailRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(creditCardConsumerDetailRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 信用卡消费记录明细
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入creditCardConsumerDetailRecord")
	public R<IPage<CreditCardConsumerDetailRecordVO>> page(CreditCardConsumerDetailRecordVO creditCardConsumerDetailRecord, Query query) {
		IPage<CreditCardConsumerDetailRecordVO> pages = creditCardConsumerDetailRecordService.selectCreditCardConsumerDetailRecordPage(Condition.getPage(query), creditCardConsumerDetailRecord);
		return R.data(pages);
	}

	/**
	 * 新增 信用卡消费记录明细
	 */
    @ApiLog("新增 信用卡消费记录明细")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入creditCardConsumerDetailRecord")
	public R save(@Valid @RequestBody CreditCardConsumerDetailRecord creditCardConsumerDetailRecord) {
		return R.status(creditCardConsumerDetailRecordService.save(creditCardConsumerDetailRecord));
	}

	/**
	 * 修改 信用卡消费记录明细
	 */
    @ApiLog("修改 信用卡消费记录明细")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入creditCardConsumerDetailRecord")
	public R update(@Valid @RequestBody CreditCardConsumerDetailRecord creditCardConsumerDetailRecord) {
		return R.status(creditCardConsumerDetailRecordService.updateById(creditCardConsumerDetailRecord));
	}

	/**
	 * 新增或修改 信用卡消费记录明细
	 */
    @ApiLog("新增或修改 信用卡消费记录明细")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入creditCardConsumerDetailRecord")
	public R submit(@Valid @RequestBody CreditCardConsumerDetailRecord creditCardConsumerDetailRecord) {
		return R.status(creditCardConsumerDetailRecordService.saveOrUpdate(creditCardConsumerDetailRecord));
	}


	/**
	 * 删除 信用卡消费记录明细
	 */
    @ApiLog("删除 信用卡消费记录明细")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(creditCardConsumerDetailRecordService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 信用卡消费记录明细
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入creditCardConsumerDetailRecord")
    public void export(CreditCardConsumerDetailRecord creditCardConsumerDetailRecord, HttpServletResponse response) {
        List<CreditCardConsumerDetailRecordExcelVo> list = creditCardConsumerDetailRecordService.exportCreditCardConsumerDetailRecord(creditCardConsumerDetailRecord);
        ExcelUtil.export(response, "信用卡消费记录明细" + DateUtil.time(), "信用卡消费记录明细", list, CreditCardConsumerDetailRecordExcelVo.class);
    }

	@GetMapping("/exportSettlement")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出结算记录", notes = "传入taxiTransactionRecord")
	public void exportSettlement(@RequestParam String date, @RequestParam  String creditCardType, HttpServletResponse response) {
		String csv = creditCardConsumerDetailRecordService.createSinopacTransactionInfo(date, creditCardType);
		try {
			response.setContentType("application/vnd.ms-excel;charset=GBK");
			response.getWriter().write(csv);
			String fileName = "pgtalkPrepay_" + DateUtil.format(DateUtil.now(), "yyyyMMdd");
			response.addHeader("Content-Disposition","attachment;filename="+new String(fileName.getBytes("UTF-8"),"ISO8859-1")+".csv");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@ApiLog("結算")
	@GetMapping("/settlement")
	@ApiOperation(value = "结算")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "date", value = "日期", paramType = "query", dataType = "string"),
	})
	public R settlement(@RequestParam String date, @RequestParam  String creditCardType) {
		return creditCardConsumerDetailRecordService.settlement(date, creditCardType);
	}
}
