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
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.vo.CreditCardConsumerRecordVO;
import org.springblade.im.excel.CreditCardConsumerRecordExcelVo;
import org.springblade.im.finance.entity.ElectronInvoice;
import org.springblade.im.finance.enums.InvoiceTypeEnum;
import org.springblade.im.service.ICreditCardConsumerRecordService;
import org.springblade.im.service.IDeliveryOrderService;
import org.springblade.im.service.IElectronInvoiceService;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.enums.PayStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 信用卡消费记录 控制器
 *
 * @author BladeX
 * @since 2021-03-22
 */
@RestController
@RequestMapping("/imAdmin/creditcardconsumerrecord")
@Api(value = "信用卡消费记录", tags = "信用卡消费记录接口")
public class CreditCardConsumerRecordController extends BladeController {

	@Autowired
	private ICreditCardConsumerRecordService creditCardConsumerRecordService;

	@Autowired
	private IElectronInvoiceService electronInvoiceService;

	@Autowired
	private IDeliveryOrderService deliveryOrderService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入creditCardConsumerRecord")
	public R<CreditCardConsumerRecord> detail(CreditCardConsumerRecord creditCardConsumerRecord) {
		CreditCardConsumerRecord detail = creditCardConsumerRecordService.getOne(Condition.getQueryWrapper(creditCardConsumerRecord));
		return R.data(detail);
	}

	/**
	 * 分页 信用卡消费记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "信用卡消费列表", notes = "传入creditCardConsumerRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id_equal", value = "流水号", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<CreditCardConsumerRecord>> list(@RequestParam Map<String, Object> creditCardConsumerRecord, Query query) {
		IPage<CreditCardConsumerRecord> pages = creditCardConsumerRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(creditCardConsumerRecord, CreditCardConsumerRecord.class).lambda().orderByDesc(CreditCardConsumerRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 信用卡消费记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "信用卡消费列表", notes = "传入creditCardConsumerRecord")
	public R<IPage<CreditCardConsumerRecordVO>> page(@RequestParam Map<String, Object> creditCardConsumerRecord, Query query) {
		IPage<CreditCardConsumerRecordVO> pages = creditCardConsumerRecordService.selectCreditCardConsumerRecordPage(Condition.getPage(query), creditCardConsumerRecord);
		return R.data(pages);
	}

	/**
	 * 新增 信用卡消费记录
	 */
	@ApiLog("新增 信用卡消费记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入creditCardConsumerRecord")
	public R save(@Valid @RequestBody CreditCardConsumerRecord creditCardConsumerRecord) {
		return R.status(creditCardConsumerRecordService.save(creditCardConsumerRecord));
	}

	/**
	 * 修改 信用卡消费记录
	 */
	@ApiLog("修改 信用卡消费记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入creditCardConsumerRecord")
	public R update(@Valid @RequestBody CreditCardConsumerRecord creditCardConsumerRecord) {
		return R.status(creditCardConsumerRecordService.updateById(creditCardConsumerRecord));
	}

	/**
	 * 新增或修改 信用卡消费记录
	 */
	@ApiLog("新增或修改 信用卡消费记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入creditCardConsumerRecord")
	public R submit(@Valid @RequestBody CreditCardConsumerRecord creditCardConsumerRecord) {
		return R.status(creditCardConsumerRecordService.saveOrUpdate(creditCardConsumerRecord));
	}


	/**
	 * 删除 信用卡消费记录
	 */
	@ApiLog("删除 信用卡消费记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(creditCardConsumerRecordService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 生成發票記錄
	 */
	@PostMapping("/createInvoice")
	@ApiOperationSupport(order = 12)
	@ApiOperation(value = "生成發票記錄", notes = "传入id")
	public R createInvoice(@RequestBody CreditCardConsumerRecord creditCardConsumerRecord) {
		if (PayStatus.SUCCESS.getCode() != creditCardConsumerRecord.getPayStatus()) {
			return R.fail("付款成功，才能生成發票");
		}
		String associateId = creditCardConsumerRecord.getAssociateId();
		Integer orderType = creditCardConsumerRecord.getOrderType();
		Long userId = creditCardConsumerRecord.getUserId();
		// 外送关联ID为平台订单号,所以要做转换
		if (OrderType.Delivery.getCode() == orderType) {
			DeliveryOrder deliveryOrder = deliveryOrderService.getDeliveryOrder(userId, associateId);
			if (Func.isEmpty(deliveryOrder)) {
				return R.fail("生成發票失敗");
			}
			associateId = deliveryOrder.getId().toString();
		}
		ElectronInvoice electronInvoiceResult = electronInvoiceService.queryElectronInvoiceByRechargeId(associateId, orderType);
		if(Func.isEmpty(electronInvoiceResult) || InvoiceTypeEnum.FILE.getCode().equals(electronInvoiceResult.getType())){
			return electronInvoiceService.createInvoice(userId, associateId, 0, orderType, creditCardConsumerRecord.getAmount());
		}
		return R.fail("請不要重複生成發票");
	}

	/**
	 * 导出 信用卡消費記錄
	 */
	@GetMapping("/export")
	@ApiOperationSupport(order = 13)
	@ApiOperation(value = "导出", notes = "传入creditCardConsumerDetailRecord")
	public void export(@RequestParam Map<String, Object> creditCardConsumerRecord, HttpServletResponse response) {
		List<CreditCardConsumerRecordExcelVo> list = creditCardConsumerRecordService.exportCreditCardConsumerRecord(creditCardConsumerRecord);
		ExcelUtil.export(response, "信用卡消費記錄" + DateUtil.time(), "信用卡消費記錄", list, CreditCardConsumerRecordExcelVo.class);
	}

	/**
	 * 主動查詢信用卡支付狀態
	 */
	@ApiLog("主動查詢信用卡支付狀態")
	@PostMapping("/activeRequestStatus")
	@ApiOperationSupport(order = 14)
	@ApiOperation(value = "主動查詢信用卡支付狀態", notes = "传入creditCardConsumerRecord")
	@RedisLock(value = "CreditCardActiveRequestStatusLock:", param = "#creditCardConsumerRecord.orderNo")
	public R activeRequestStatus(@Valid @RequestBody CreditCardConsumerRecord creditCardConsumerRecord) {
		return creditCardConsumerRecordService.activeRequestStatus(creditCardConsumerRecord);
	}
}
