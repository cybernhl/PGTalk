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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.TransferBank;
import org.springblade.im.service.ITransferBankService;
import org.springblade.im.finance.vo.TransferBankVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 汇款银行卡管理 控制器
 *
 * @author BladeX
 * @since 2021-01-28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/transferbank")
@Api(value = "汇款银行卡管理", tags = "汇款银行卡管理接口")
public class TransferBankController extends BladeController {

	private final ITransferBankService transferBankService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入transferBank")
	public R<TransferBank> detail(TransferBank transferBank) {
		TransferBank detail = transferBankService.getOne(Condition.getQueryWrapper(transferBank));
		return R.data(detail);
	}

	/**
	 * 分页 汇款银行卡管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "汇款银行卡管理", notes = "传入transferBank")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "accountType_equal", value = "账号类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "bankName_like", value = "银行名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "string"),
	})
	public R<IPage<TransferBank>> list(@ApiIgnore @RequestParam Map<String, Object> transferBank, Query query) {
		IPage<TransferBank> pages = transferBankService.page(Condition.getPage(query),
			Condition.getQueryWrapper(transferBank, TransferBank.class).lambda().orderByAsc(TransferBank::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 汇款银行卡管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入transferBank")
	public R<IPage<TransferBankVO>> page(TransferBankVO transferBank, Query query) {
		IPage<TransferBankVO> pages = transferBankService.selectTransferBankPage(Condition.getPage(query), transferBank);
		return R.data(pages);
	}

	/**
	 * 新增 汇款银行卡管理
	 */
    @ApiLog("新增 汇款银行卡管理")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入transferBank")
	public R save(@Valid @RequestBody TransferBank transferBank) {
		return R.status(transferBankService.save(transferBank));
	}

	/**
	 * 修改 汇款银行卡管理
	 */
    @ApiLog("启用/禁用 汇款银行卡")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "启用/禁用汇款银行卡", notes = "传入transferBank")
	public R update(@Valid @RequestBody TransferBank transferBank) {
    	transferBank.setOperator(AuthUtil.getUserName());
    	transferBank.setUpdateTime(LocalDateTime.now());
		return R.status(transferBankService.updateById(transferBank));
	}

	/**
	 * 新增或修改 汇款银行卡管理
	 */
    @ApiLog("新增或修改 汇款银行卡管理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入transferBank")
	public R submit(@Valid @RequestBody TransferBank transferBank) {
		transferBank.setOperator(AuthUtil.getUserName());
		transferBank.setUpdateTime(LocalDateTime.now());
		return R.status(transferBankService.saveOrUpdate(transferBank));
	}


	/**
	 * 删除 汇款银行卡管理
	 */
    @ApiLog("删除 汇款银行卡管理")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(transferBankService.removeByIds(Func.toLongList(ids)));
	}


}
