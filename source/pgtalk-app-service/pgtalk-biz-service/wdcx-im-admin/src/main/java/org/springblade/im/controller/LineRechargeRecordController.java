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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.excel.LineRechargeRecordExcelVo;
import org.springblade.im.finance.dto.LinePayRefundDTO;
import org.springblade.im.finance.dto.LineRechargeRecordDTO;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.vo.LineRechargeRecordVO;
import org.springblade.im.service.ILineRechargeRecordService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;


/**
 * ATM充值記錄 控制器
 *
 * @author BladeX
 * @since 2020-04-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/linerecharge")
@Api(value = "ATM線下充值記錄管理", tags = "ATM線下充值記錄接口")
public class LineRechargeRecordController extends BladeController {

	private ILineRechargeRecordService lineRechargeRecordService;


	/**
	 * 自定义分页 ATM充值記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "ATM充值記錄列表", notes = "传入lineRechargeRecord")
	public R<IPage<LineRechargeRecordVO>> page(LineRechargeRecordDTO lineRechargeRecord, Query query) {
		IPage<LineRechargeRecordVO> pages = lineRechargeRecordService.selectLineRechargeRecordPage(Condition.getPage(query), lineRechargeRecord);
		return R.data(pages);
	}

	/**
	 *ATM充值記錄詳情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order =2)
	@ApiOperation(value = "ATM充值記錄詳情", notes = "传入主鍵id")
	public R<LineRechargeRecordVO> detail(Long id) {
		LineRechargeRecordVO  detail = lineRechargeRecordService.selectLineRechargeRecordDetail(id);
		return R.data(detail);
	}

	/**
	 * 審批，審批成功或失敗
	 */
	@ApiLog("线下汇款審核")
	@PostMapping("/edit")
	@ApiOperationSupport(order =3)
	@ApiOperation(value = "審核", notes = "传入 lineRechargeRecordVO")
	@RedisLock(value="ATM_",waitTime=10,param="#lineRechargeRecordVO.id")
	public R edit(@RequestBody LineRechargeRecordVO lineRechargeRecordVO) {
		return lineRechargeRecordService.edit(lineRechargeRecordVO);
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出ATM充值記錄列表", notes = "传入lineRechargeRecord")
	public void export(LineRechargeRecordDTO lineRechargeRecord,HttpServletResponse response){
		List<LineRechargeRecordExcelVo> rechargeRecordExcelVos = lineRechargeRecordService.getLineRechargeRecordExcelVo(lineRechargeRecord);
		ExcelUtil.export(response, "充值記錄列表" + DateUtil.time(), "充值記錄表", rechargeRecordExcelVos, LineRechargeRecordExcelVo.class);
	}

	@GetMapping("/lineRechargeNotice")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "汇款通知")
	public R lineRechargeNotice() {
		List<LineRechargeRecord> lineRechargeRecordList = lineRechargeRecordService.getLineRechargeRecordList(1, 0);
		int size = lineRechargeRecordList.size();
		return R.data(size);
	}

	@GetMapping("/bankOrderInquiry")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "汇款订单查询")
	public R bankOrderInquiry(String id) {
		return lineRechargeRecordService.bankOrderInquiry(Long.parseLong(id));
	}

	/**
	 * 重新生成發票記錄
	 */
	@PostMapping("/createAgain")
	@ApiOperationSupport(order = 12)
	@ApiOperation(value = "重新生成發票記錄", notes = "传入id")
	public R createAgain(@RequestBody LineRechargeRecordVO lineRechargeRecordVO) {
		return lineRechargeRecordService.liveCreateInvoice(lineRechargeRecordVO.getId());
	}

	/**
	 * 查詢發票明細
	 * @param  invoiceId
	 * @return
	 */
	@GetMapping("/queryInvoice")
	@ApiOperationSupport(order = 13)
	@ApiOperation(value = "查詢發票明細（調用第三方接口）")
	public R queryInvoice(Long invoiceId) {
		return lineRechargeRecordService.queryInvoiceItem(invoiceId);
	}

	@ApiLog("LinePay退款")
	@PostMapping("/linePayRefund")
	@ApiOperationSupport(order = 14)
	@ApiOperation(value = "LinePay退款")
	public R linePayRefund(@RequestBody LinePayRefundDTO linePayRefundDTO) {
		return lineRechargeRecordService.linePayRefund(linePayRefundDTO);
	}
}
