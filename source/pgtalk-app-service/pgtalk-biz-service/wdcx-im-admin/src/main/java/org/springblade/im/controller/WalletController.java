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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.model.dto.MoneyOperateDTO;
import org.springblade.im.service.IWalletService;
import org.springblade.im.finance.vo.WalletVO;
import org.springblade.im.wrapper.WalletWrapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 *  控制器
 *
 * @author Tyd
 * @since 2020-03-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/wallet")
@Api(value = "钱包资金", tags = "钱包资金接口")
public class WalletController extends BladeController {

	private IWalletService walletService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入wallet")
	public R<WalletVO> detail(Wallet wallet) {
		return R.data(walletService.detail(wallet));
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入wallet")
	public R<IPage<WalletVO>> list(Wallet wallet, Query query) {
		IPage<Wallet> pages = walletService.page(Condition.getPage(query), Condition.getQueryWrapper(wallet));
		return R.data(WalletWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入wallet")
	public R<IPage<WalletVO>> page(WalletVO wallet, Query query) {
		IPage<WalletVO> pages = walletService.selectWalletPage(Condition.getPage(query), wallet);
		return R.data(pages);
	}

	/**
	 * 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入wallet")
	public R save(@Valid @RequestBody Wallet wallet) {
		return R.status(walletService.save(wallet));
	}

	/**
	 * 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入wallet")
	public R update(@Valid @RequestBody Wallet wallet) {
		return R.status(walletService.updateById(wallet));
	}

	/**
	 * 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入wallet")
	public R submit(@Valid @RequestBody Wallet wallet) {
		return R.status(walletService.saveOrUpdate(wallet));
	}


	/**
	 * 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(walletService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 加/扣点
	 */
	@ApiLog("操作加/扣点")
	@PostMapping("/moneyOperate")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "加/扣点")
	public R moneyOperate(@Valid @RequestBody MoneyOperateDTO moneyOperate, HttpServletRequest request) {
		moneyOperate.setIpAddress(WebUtil.getIP(request));
		return walletService.moneyOperate(moneyOperate);
	}
}
