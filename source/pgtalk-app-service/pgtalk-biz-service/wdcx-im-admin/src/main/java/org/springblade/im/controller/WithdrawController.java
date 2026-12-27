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
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.WithdrawExcelVo;
import org.springblade.im.finance.dto.WithdrawDTO;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.finance.vo.WithdrawVO;
import org.springblade.im.service.IWithdrawService;
import org.springblade.im.wrapper.WithdrawWrapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 提现记录 控制器
 *
 * @author Tyd
 * @since 2020-03-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/withdraw")
@Api(value = "提现记录", tags = "提现记录接口")
public class WithdrawController extends BladeController {

	private IWithdrawService withdrawService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入withdraw")
	public R<WithdrawVO> detail(Long id) {

		WithdrawVO detail = withdrawService.detail(id);

		if (Func.isEmpty(detail)) {
			return R.fail("提现记录不存在");
		}

		return R.data(WithdrawWrapper.build().entityVOv2(detail));
	}

	/**
	 * 分页 提现记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入withdraw")
	public R<IPage<WithdrawVO>> list(Withdraw withdraw, Query query) {
		IPage<Withdraw> pages = withdrawService.page(Condition.getPage(query), Condition.getQueryWrapper(withdraw));
		return R.data(WithdrawWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 提现记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "提现记录列表", notes = "传入withdraw")
	public R<IPage<WithdrawVO>> page(WithdrawDTO withdraw, Query query) {
		IPage<WithdrawVO> pages = withdrawService.selectWithdrawPage(Condition.getPage(query), withdraw,null);
		return R.data(WithdrawWrapper.build().pageVOv2(pages));
	}

	/**
	 * 新增 提现记录
	 */
	@ApiLog("新增 提现")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入withdraw")
	public R save(@Valid @RequestBody Withdraw withdraw) {
		withdraw.setOperator(AuthUtil.getUserName());
		return R.status(withdrawService.save(withdraw));
	}

	/**
	 * 修改 提现记录
	 */
	@ApiLog("修改 提现")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入withdraw")
	@RedisLock(value = "UpdateWithdrawLock:", param = "#withdraw.id")
	public R update(@Valid @RequestBody Withdraw withdraw) {
		withdraw.setOperator(AuthUtil.getUserName());
		return withdrawService.updateWithdraw(withdraw);
	}

	/**
	 * 新增或修改 提现记录
	 */
	@ApiLog("新增或修改 提现")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入withdraw")
	public R submit(@Valid @RequestBody Withdraw withdraw) {
		withdraw.setOperator(AuthUtil.getUserName());
		return R.status(withdrawService.saveOrUpdate(withdraw));
	}

	/**
	 * 删除 提现记录
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(withdrawService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =8)
	@ApiOperation(value = "导出提現記錄", notes = "传入walletHistory")
	public void export(WithdrawDTO withdraw, HttpServletResponse response){
		List<WithdrawExcelVo> list = withdrawService.exportWithdraw(withdraw,null);
		ExcelUtil.export(response, "提現記錄" + DateUtil.time(), "提現記錄", list, WithdrawExcelVo.class);
	}

	@ApiLog("批量結賬中")
	@PostMapping("/batchBillPlease")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "批量結賬", notes = "传入ids")
	public R batchBillPlease(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return withdrawService.batchBillPlease(Func.toLongList(ids));
	}

	@GetMapping("/withdrawNotice")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "提现通知")
	public R withdrawNotice() {
		List<Withdraw> withdrawList = withdrawService.getWithdrawList(0);
		int size = withdrawList.size();
		return R.data(size);
	}

	@ApiLog("批量发起結賬")
	@GetMapping("/batchSquareAccounts")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "批量发起結賬", notes = "")
	public R batchSquareAccounts(@RequestParam Integer checkoutPeriod) {
		return withdrawService.batchSquareAccounts(checkoutPeriod);
	}

	/**
	 * 更新结账退还
	 */
	@ApiLog("更新结账退还")
	@PostMapping("/updateWithdrawRefundAmount")
	@ApiOperationSupport(order = 12)
	@RedisLock(value = "UpdateWithdrawLock:", param = "#withdraw.id")
	@ApiOperation(value = "更新结账退还", notes = "传入id,refundAmount,refundRemark")
	public R updateWithdrawRefundAmount(@RequestBody Withdraw withdraw) {
		return withdrawService.updateWithdrawRefundAmount(withdraw);
	}

}
