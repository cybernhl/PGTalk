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
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.WalletHistoryDTO;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.excel.WalletHistoryExcelVo;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.finance.vo.WalletHistoryVO;
import org.springblade.im.wrapper.WalletHistoryWrapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 *  控制器
 *
 * @author Tyd
 * @since 2020-03-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/wallethistory")
@Api(value = "交易明细", tags = "交易明细接口")
public class WalletHistoryController extends BladeController {

	private IWalletHistoryService walletHistoryService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入walletHistory")
	public R<WalletHistoryVO> detail(WalletHistory walletHistory) {
		WalletHistory detail = walletHistoryService.getOne(Condition.getQueryWrapper(walletHistory));
		return R.data(WalletHistoryWrapper.build().entityVO(detail));
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入walletHistory")
	public R<IPage<WalletHistoryVO>> list(WalletHistory walletHistory, Query query) {
		IPage<WalletHistory> pages = walletHistoryService.page(Condition.getPage(query), Condition.getQueryWrapper(walletHistory));
		return R.data(WalletHistoryWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "钱包记录", notes = "传入walletHistory")
	public R<IPage<WalletHistoryVO>> page(WalletHistoryDTO walletHistory, Query query) {
		IPage<WalletHistoryVO> pages = walletHistoryService.selectWalletHistoryPage(Condition.getPage(query), walletHistory);
		return R.data(WalletHistoryWrapper.build().pageVOv2(pages));
	}

	/**
	 * 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入walletHistory")
	public R save(@Valid @RequestBody WalletHistory walletHistory) {
		return R.status(walletHistoryService.save(walletHistory));
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入walletHistory")
	public R update(@Valid @RequestBody WalletHistory walletHistory) {
		return R.status(walletHistoryService.updateById(walletHistory));
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入walletHistory")
	public R submit(@Valid @RequestBody WalletHistory walletHistory) {
		return R.status(walletHistoryService.saveOrUpdate(walletHistory));
	}


	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(walletHistoryService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出錢包記錄列表", notes = "传入walletHistory")
	public void export(WalletHistoryDTO walletHistory, HttpServletResponse response){
		List<WalletHistoryExcelVo> list = walletHistoryService.exportWalletHistory(walletHistory);
		ExcelUtil.export(response, "錢包記錄" + DateUtil.time(), "錢包記錄", list, WalletHistoryExcelVo.class);
	}
}
