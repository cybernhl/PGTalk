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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.UserCreditCardExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.vo.UserCreditCardVO;
import org.springblade.im.service.IUserCreditCardService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 信用卡 控制器
 *
 * @author BladeX
 * @since 2021-09-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("/usercreditcard")
@Api(value = "信用卡", tags = "信用卡接口")
public class UserCreditCardController extends BladeController {

	private final IUserCreditCardService userCreditCardService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userCreditCard")
	public R<UserCreditCard> detail(UserCreditCard userCreditCard) {
		UserCreditCard detail = userCreditCardService.getOne(Condition.getQueryWrapper(userCreditCard));
		return R.data(detail);
	}

	/**
	 * 分页 信用卡
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userCreditCard")
	public R<IPage<UserCreditCard>> list(UserCreditCard userCreditCard, Query query) {
		IPage<UserCreditCard> pages = userCreditCardService.page(Condition.getPage(query), Condition.getQueryWrapper(userCreditCard));
		return R.data(pages);
	}

	/**
	 * 自定义分页 信用卡
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入userCreditCard")
	public R<IPage<UserCreditCardVO>> page(UserCreditCardVO userCreditCard, Query query) {
		IPage<UserCreditCardVO> pages = userCreditCardService.selectUserCreditCardPage(Condition.getPage(query), userCreditCard);
		return R.data(pages);
	}

	/**
	 * 新增 信用卡
	 */
    @ApiLog("新增 信用卡")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userCreditCard")
	public R save(@Valid @RequestBody UserCreditCard userCreditCard) {
		return R.status(userCreditCardService.save(userCreditCard));
	}

	/**
	 * 修改 信用卡
	 */
    @ApiLog("修改 信用卡")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userCreditCard")
	public R update(@Valid @RequestBody UserCreditCard userCreditCard) {
		return R.status(userCreditCardService.updateById(userCreditCard));
	}

	/**
	 * 新增或修改 信用卡
	 */
    @ApiLog("新增或修改 信用卡")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userCreditCard")
	public R submit(@Valid @RequestBody UserCreditCard userCreditCard) {
		return R.status(userCreditCardService.saveOrUpdate(userCreditCard));
	}


	/**
	 * 删除 信用卡
	 */
    @ApiLog("删除 信用卡")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userCreditCardService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 信用卡
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入userCreditCard")
    public void export(UserCreditCard userCreditCard, HttpServletResponse response) {
        List<UserCreditCardExcelVo> list = userCreditCardService.exportUserCreditCard(userCreditCard);
        ExcelUtil.export(response, "信用卡" + DateUtil.time(), "信用卡", list, UserCreditCardExcelVo.class);
    }

}
