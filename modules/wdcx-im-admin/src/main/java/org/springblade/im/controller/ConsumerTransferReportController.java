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
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.excel.ConsumerTransferReportExcelVO;
import org.springblade.im.finance.vo.ConsumerTransferReportVO;
import org.springblade.im.service.IConsumerTransferRecordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 消费转账统计 控制器
 *
 * @author BladeX
 * @since 2021-03-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/consumertransferreport")
@Api(value = "商家營業額報表", tags = "商家營業額報表接口")
public class ConsumerTransferReportController extends BladeController {

	private final IConsumerTransferRecordService consumerTransferRecordService;

	/**
	 * 自定义分页 商家營業額報表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入consumerTransferRecord")
	public R<IPage<ConsumerTransferReportVO>> page(ConsumerTransferReportVO consumerTransferReport, Query query) {
		IPage<ConsumerTransferReportVO> pages = consumerTransferRecordService.selectConsumerTransferReportPage(Condition.getPage(query), consumerTransferReport);
		return R.data(pages);
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "导出商家營業額報表", notes = "传入consumerTransferRecord")
	public void export(ConsumerTransferReportVO consumerTransferReport, HttpServletResponse response) {
		List<ConsumerTransferReportExcelVO> list = consumerTransferRecordService.exportConsumerTransferReport(consumerTransferReport);
		ExcelUtil.export(response, "商家營業額報表" + DateUtil.time(), "商家營業額報表", list, ConsumerTransferReportExcelVO.class);
	}
}
