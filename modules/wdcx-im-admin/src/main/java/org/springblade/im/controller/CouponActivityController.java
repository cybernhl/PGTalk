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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.joda.time.PeriodType;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.dto.CouponActivityDTO;
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.vo.CouponActivityVO;
import org.springblade.coupon.vo.Expiration;
import org.springblade.im.excel.CouponActivityExcelVo;
import org.springblade.im.service.ICouponActivityService;
import org.springblade.im.service.ICouponTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 優惠券活動 控制器
 *
 * @author BladeX
 * @since 2022-02-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/couponactivity")
@Api(value = "優惠券活動", tags = "優惠券活動接口")
public class CouponActivityController extends BladeController {

	private final ICouponActivityService couponActivityService;

	private final ICouponTemplateService couponTemplateService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入couponActivity")
	public R<CouponActivity> detail(CouponActivity couponActivity) {
		CouponActivity detail = couponActivityService.getOne(Condition.getQueryWrapper(couponActivity));
		return R.data(detail);
	}

	/**
	 * 分页 優惠券活動
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入couponActivity")
	public R<IPage<CouponActivityVO>> list(CouponActivityDTO couponActivityDTO, Query query) {
		IPage<CouponActivityVO> pages = couponActivityService.selectCouponActivityPage(Condition.getPage(query),couponActivityDTO);
		return R.data(pages);
	}

	/**
	 * 自定义分页 優惠券活動
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入couponActivity")
	public R<IPage<CouponActivityVO>> page(CouponActivityDTO couponActivity, Query query) {
		IPage<CouponActivityVO> pages = couponActivityService.selectCouponActivityPage(Condition.getPage(query), couponActivity);
		return R.data(pages);
	}

	/**
	 * 新增 優惠券活動
	 */
    @ApiLog("新增 優惠券活動")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入couponActivity")
	public R save(@Valid @RequestBody CouponActivityDTO couponActivity) {
		R couponTemplate = checkredemptionCouponTemplate(couponActivity.getTemplateId());
		if (!couponTemplate.isSuccess()){
			return couponTemplate;
		}
		if (couponActivity.getGiveType()==2){
			R checkredemptionCodeId = checkredemptionCodeId(couponActivity.getCouponCode());
			if (!checkredemptionCodeId.isSuccess()){
				return checkredemptionCodeId;
			}
		}
		couponActivity.setOperator(AuthUtil.getUserName());
		return R.status(couponActivityService.saveCouponActivity(couponActivity));
	}

	/**
	 * 修改 優惠券活動
	 */
    @ApiLog("修改 優惠券活動")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入couponActivity")
	public R update(@Valid @RequestBody CouponActivity couponActivity) {
		CouponActivity activity = couponActivityService.getById(couponActivity.getId());
		R couponTemplate = checkredemptionCouponTemplate(activity.getTemplateId());
		if (!couponTemplate.isSuccess()){
			return couponTemplate;
		}
		return R.status(couponActivityService.updateById(couponActivity));
	}

	/**
	 * 新增或修改 優惠券活動
	 */
    @ApiLog("新增或修改 優惠券活動")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入couponActivity")
	public R submit(@Valid @RequestBody CouponActivity couponActivity) {
		R couponTemplate = checkredemptionCouponTemplate(couponActivity.getTemplateId());
		if (!couponTemplate.isSuccess()){
			return couponTemplate;
		}
		return R.status(couponActivityService.saveOrUpdate(couponActivity));
	}


	/**
	 * 删除 優惠券活動
	 */
    @ApiLog("删除 優惠券活動")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(couponActivityService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 優惠券活動
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入couponActivity")
    public void export(CouponActivity couponActivity, HttpServletResponse response) {
        List<CouponActivityExcelVo> list = couponActivityService.exportCouponActivity(couponActivity);
        ExcelUtil.export(response, "優惠券活動" + DateUtil.time(), "優惠券活動", list, CouponActivityExcelVo.class);
    }

    public R checkredemptionCodeId(String couponCode){
		String s = Func.toStr(couponCode);
		CouponActivity one = couponActivityService.lambdaQuery().eq(CouponActivity::getCouponCode, s).one();
		if (one !=null){
			return R.fail(couponCode + "券碼已存在，請重新輸入券碼");
		}
		return R.status(true);
	}

	public R checkredemptionCouponTemplate(String CouponTemplateId){
		String s = Func.toStr(CouponTemplateId);
		CouponTemplate template = couponTemplateService.lambdaQuery().eq(CouponTemplate::getId, s).eq(CouponTemplate::getStatus, IsEnable.enabled.getCode()).one();
		if (template ==null){
			return R.fail("優惠券ID未發佈");
		}else {
			Expiration expiration = JSON.parseObject(template.getExpiration(), Expiration.class);
			if (template.getPeriodType().equals(1)){
				//固定時間
				//比較當前日期
				LocalDateTime time = LocalDateTime.now();
				int compare = time.compareTo(expiration.getExpiredTime());
				if (compare <0){
					return R.status(true);
				}else {
					return R.fail("優惠券ID已過期");
				}
			}
		}
		return R.status(true);
	}
}
