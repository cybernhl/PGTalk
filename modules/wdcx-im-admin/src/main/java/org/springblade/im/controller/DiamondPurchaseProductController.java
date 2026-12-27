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
import org.springblade.im.excel.WalletHistoryExcelVo;
import org.springblade.im.finance.dto.DiamondPurchaseProductDTO;
import org.springblade.im.finance.dto.WalletHistoryDTO;
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.vo.DiamondPurchaseProductVO;
import org.springblade.im.service.IDiamondPurchaseProductService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 鑽石產品 控制器
 *
 * @author BladeX
 * @since 2021-06-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/diamondpurchaseproduct")
@Api(value = "鑽石產品", tags = "鑽石產品接口")
public class DiamondPurchaseProductController extends BladeController {

	private final IDiamondPurchaseProductService diamondPurchaseProductService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入diamondPurchaseProduct")
	public R<DiamondPurchaseProduct> detail(DiamondPurchaseProduct diamondPurchaseProduct) {
		DiamondPurchaseProduct detail = diamondPurchaseProductService.getOne(Condition.getQueryWrapper(diamondPurchaseProduct));
		return R.data(detail);
	}

	/**
	 * 分页 鑽石產品
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入diamondPurchaseProduct")
	public R<IPage<DiamondPurchaseProduct>> list(DiamondPurchaseProduct diamondPurchaseProduct, Query query) {
		IPage<DiamondPurchaseProduct> pages = diamondPurchaseProductService.page(Condition.getPage(query), Condition.getQueryWrapper(diamondPurchaseProduct));
		return R.data(pages);
	}

	/**
	 * 自定义分页 鑽石產品
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入diamondPurchaseProduct")
	public R<IPage<DiamondPurchaseProductVO>> page(DiamondPurchaseProductDTO diamondPurchaseProduct, Query query) throws Exception {
		IPage<DiamondPurchaseProductVO> pages = diamondPurchaseProductService.selectDiamondPurchaseProductPage(Condition.getPage(query), diamondPurchaseProduct);
		return R.data(pages);
	}

	/**
	 * 新增 鑽石產品
	 */
	@ApiLog("新增 鑽石產品")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入diamondPurchaseProduct")
	public R save(@Valid @RequestBody DiamondPurchaseProduct diamondPurchaseProduct) {
		return R.status(diamondPurchaseProductService.save(diamondPurchaseProduct));
	}

	/**
	 * 修改 鑽石產品
	 */
	@ApiLog("修改 鑽石產品")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入diamondPurchaseProduct")
	public R update(@Valid @RequestBody DiamondPurchaseProduct diamondPurchaseProduct) {
		return R.status(diamondPurchaseProductService.updateById(diamondPurchaseProduct));
	}

	/**
	 * 新增或修改 鑽石產品
	 */
	@ApiLog("新增或修改 鑽石產品")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入diamondPurchaseProduct")
	public R submit(@Valid @RequestBody DiamondPurchaseProduct diamondPurchaseProduct) {
		return R.status(diamondPurchaseProductService.saveOrUpdate(diamondPurchaseProduct));
	}


	/**
	 * 删除 鑽石產品
	 */
	@ApiLog("删除 鑽石產品")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(diamondPurchaseProductService.removeByIds(Func.toLongList(ids)));
	}
}
