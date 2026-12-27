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
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.operation.entity.Advert;
import org.springblade.im.service.IAdvertService;
import org.springblade.im.operation.vo.AdvertVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Date;
import java.util.Map;

/**
 * 广告 控制器
 *
 * @author BladeX
 * @since 2020-06-03
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/advert")
@Api(value = "广告", tags = "广告接口")
public class AdvertController extends BladeController {

	private IAdvertService advertService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入advert")
	public R<Advert> detail(Advert advert) {
		Advert detail = advertService.getOne(Condition.getQueryWrapper(advert));
		return R.data(detail);
	}

	/**
	 * 分页 广告
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "广告列表", notes = "传入advert")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "type_equal", value = "类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "advertType_equal", value = "广告类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "publishFlag_equal", value = "状态", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "appType_equal", value = "app類型 0.app首頁 1.pgmovie", paramType = "query", dataType = "string"),
	})
	public R<IPage<Advert>> list(@ApiIgnore @RequestParam Map<String, Object> advert, Query query) {
		advert.putIfAbsent("appType_equal","0");
		boolean defaultAdvertType = Func.isEmpty(advert.get("advertType_equal"));
		IPage<Advert> pages = advertService.page(Condition.getPage(query), Condition.getQueryWrapper(advert, Advert.class).lambda()
				.in(defaultAdvertType, Advert::getAdvertType, Func.toIntList("0,1,2"))
			.orderByDesc(Advert::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 广告
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入advert")
	public R<IPage<AdvertVO>> page(AdvertVO advert, Query query) {
		IPage<AdvertVO> pages = advertService.selectAdvertPage(Condition.getPage(query), advert);
		return R.data(pages);
	}

	/**
	 * 新增 广告
	 */
    @ApiLog("新增 广告")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入advert")
	public R save(@Valid @RequestBody Advert advert) {
		advert.setOperator(AuthUtil.getUserName());
		return R.status(advertService.save(advert));
	}

	/**
	 * 修改 广告
	 */
    @ApiLog("修改 广告")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入advert")
	public R update(@Valid @RequestBody Advert advert) {
		advert.setOperator(AuthUtil.getUserName());
		return R.status(advertService.updateById(advert));
	}

	/**
	 * 新增或修改 广告
	 */
    @ApiLog("新增或修改 广告")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入advert")
	public R submit(@Valid @RequestBody Advert advert) {
		advert.setOperator(AuthUtil.getUserName());
		Date publishTime = advert.getPublishTime();
		if (Func.isEmpty(publishTime) && advert.getPublishFlag() == 1) {
			advert.setPublishTime(DateUtil.now());
		}
		if (IsEnable.isEnable(advert.getIsSetTakeDownTime()) && Func.isEmpty(advert.getLaunchTime())) {
			advert.setLaunchTime(DateUtil.now());
		}
		boolean flag = advertService.saveOrUpdate(advert);
		return R.status(flag);
	}


	/**
	 * 删除 广告
	 */
    @ApiLog("删除 广告")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(advertService.removeByIds(Func.toLongList(ids)));
	}


}
