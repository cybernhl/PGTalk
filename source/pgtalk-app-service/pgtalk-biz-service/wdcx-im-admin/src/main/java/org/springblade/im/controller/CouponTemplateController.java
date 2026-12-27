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
import org.springblade.coupon.dto.CouponTemplateDTO;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.vo.CouponTemplateVO;
import org.springblade.im.excel.CouponTemplateExcelVo;
import org.springblade.im.service.ICouponTemplateService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 優惠券模板 控制器
 *
 * @author BladeX
 * @since 2022-02-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/coupontemplate")
@Api(value = "優惠券模板", tags = "優惠券模板接口")
public class CouponTemplateController extends BladeController {

	private final ICouponTemplateService couponTemplateService;


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入couponTemplate")
	public R<CouponTemplate> detail(CouponTemplate couponTemplate) {
		CouponTemplate detail = couponTemplateService.getOne(Condition.getQueryWrapper(couponTemplate));
		return R.data(detail);
	}

	/**
	 * 分页 優惠券模板
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入couponTemplate")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTimege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTimele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "category_equal", value = "優惠券分類", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "name_like", value = "活動名", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "id_equal", value = "優惠券ID", paramType = "query", dataType = "string"),
	})
	public R<IPage<CouponTemplate>> list(@RequestParam Map<String, Object> couponTemplate, Query query) {
		IPage<CouponTemplate> pages = couponTemplateService.page(Condition.getPage(query), Condition.getQueryWrapper(couponTemplate,CouponTemplate.class).lambda()
			.orderByDesc(CouponTemplate::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 優惠券模板
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入couponTemplate")
	public R<IPage<CouponTemplateVO>> page(CouponTemplateVO couponTemplate, Query query) {
		IPage<CouponTemplateVO> pages = couponTemplateService.selectCouponTemplatePage(Condition.getPage(query), couponTemplate);
		return R.data(pages);
	}

	/**
	 * 新增 優惠券模板
	 */
    @ApiLog("新增 優惠券模板")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入couponTemplate")
	public R save(@Valid @RequestBody CouponTemplateDTO couponTemplate) {
		return couponTemplateService.saveCouponTemplate(couponTemplate);
	}

	/**
	 * 修改 優惠券模板
	 */
    @ApiLog("修改 優惠券模板")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入couponTemplate")
	public R update(@Valid @RequestBody CouponTemplate couponTemplate) {
		return R.status(couponTemplateService.updateById(couponTemplate));
	}

	/**
	 * 新增或修改 優惠券模板
	 */
    @ApiLog("新增或修改 優惠券模板")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入couponTemplate")
	public R submit(@Valid @RequestBody CouponTemplate couponTemplate) {
		return R.status(couponTemplateService.saveOrUpdate(couponTemplate));
	}


	/**
	 * 删除 優惠券模板
	 */
    @ApiLog("删除 優惠券模板")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(couponTemplateService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 優惠券模板
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入couponTemplate")
    public void export(CouponTemplate couponTemplate, HttpServletResponse response) {
        List<CouponTemplateExcelVo> list = couponTemplateService.exportCouponTemplate(couponTemplate);
        ExcelUtil.export(response, "優惠券模板" + DateUtil.time(), "優惠券模板", list, CouponTemplateExcelVo.class);
    }
}
