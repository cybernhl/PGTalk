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
import org.springblade.coupon.entity.Coupon;
import org.springblade.coupon.vo.CouponVO;
import org.springblade.im.excel.CouponExcelVo;
import org.springblade.im.service.ICouponService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 用戶優惠券 控制器
 *
 * @author BladeX
 * @since 2022-02-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/coupon")
@Api(value = "用戶優惠券", tags = "用戶優惠券接口")
public class CouponController extends BladeController {

	private final ICouponService couponService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入coupon")
	public R<Coupon> detail(Coupon coupon) {
		Coupon detail = couponService.getOne(Condition.getQueryWrapper(coupon));
		return R.data(detail);
	}

	/**
	 * 分页 用戶優惠券
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入coupon")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "useTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "useTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "userId_equal", value = "用戶id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "couponName_like", value = "券名", paramType = "query", dataType = "string"),
	})
	public R<IPage<Coupon>> list(@RequestParam Map<String, Object> coupon, Query query) {
		IPage<Coupon> pages = couponService.page(Condition.getPage(query), Condition.getQueryWrapper(coupon,Coupon.class).lambda().orderByDesc(Coupon::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 用戶優惠券
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入coupon")
	public R<IPage<CouponVO>> page(CouponVO coupon, Query query) {
		IPage<CouponVO> pages = couponService.selectCouponPage(Condition.getPage(query), coupon);
		return R.data(pages);
	}

	/**
	 * 新增 用戶優惠券
	 */
    @ApiLog("新增 用戶優惠券")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入coupon")
	public R save(@Valid @RequestBody Coupon coupon) {
		return R.status(couponService.save(coupon));
	}

	/**
	 * 修改 用戶優惠券
	 */
    @ApiLog("修改 用戶優惠券")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入coupon")
	public R update(@Valid @RequestBody Coupon coupon) {
		return R.status(couponService.updateById(coupon));
	}

	/**
	 * 新增或修改 用戶優惠券
	 */
    @ApiLog("新增或修改 用戶優惠券")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入coupon")
	public R submit(@Valid @RequestBody Coupon coupon) {
		return R.status(couponService.saveOrUpdate(coupon));
	}


	/**
	 * 删除 用戶優惠券
	 */
    @ApiLog("删除 用戶優惠券")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(couponService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 用戶優惠券
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入coupon")
    public void export(Coupon coupon, HttpServletResponse response) {
        List<CouponExcelVo> list = couponService.exportCoupon(coupon);
        ExcelUtil.export(response, "用戶優惠券" + DateUtil.time(), "用戶優惠券", list, CouponExcelVo.class);
    }

}
