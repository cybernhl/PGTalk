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
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.vo.LiveGiftVO;
import org.springblade.im.service.ILiveGiftService;
import org.springblade.im.service.ILiveRandomGiftPrizeService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 直播礼物 控制器
 *
 * @author BladeX
 * @since 2021-01-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livegift")
@Api(value = "直播礼物", tags = "直播礼物接口")
public class LiveGiftController extends BladeController {

	private final ILiveGiftService liveGiftService;

	private final ILiveRandomGiftPrizeService liveRandomGiftPrizeService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveGift")
	public R<LiveGift> detail(LiveGift liveGift) {
		LiveGift detail = liveGiftService.getOne(Condition.getQueryWrapper(liveGift));
		return R.data(detail);
	}

	/**
	 * 分页 直播礼物
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播礼物", notes = "传入liveGift")
	public R<IPage<LiveGift>> list(LiveGift liveGift, Query query) {
		IPage<LiveGift> pages = liveGiftService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveGift).lambda().orderByAsc(LiveGift::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播礼物
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveGift")
	public R<IPage<LiveGiftVO>> page(LiveGiftVO liveGift, Query query) {
		IPage<LiveGiftVO> pages = liveGiftService.selectLiveGiftPage(Condition.getPage(query), liveGift);
		return R.data(pages);
	}

	/**
	 * 新增 直播礼物
	 */
	@CacheEvict(cacheNames = "LiveGiftListCache", key = "#currencyType")
    @ApiLog("新增 直播礼物")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveGift")
	public R save(@Valid @RequestBody LiveGift liveGift) {
		return R.status(liveGiftService.save(liveGift));
	}

	/**
	 * 修改 直播礼物
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "LiveGiftListCache", key = "#liveGift.currencyType"),
		@CacheEvict(cacheNames = "LiveGiftCache", key = "#liveGift.id", condition = "#liveGift.id != null")
	})
    @ApiLog("修改 直播礼物")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveGift")
	public R update(@Valid @RequestBody LiveGift liveGift) {
		return R.status(liveGiftService.updateById(liveGift));
	}

	/**
	 * 新增或修改 直播礼物
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "LiveGiftListCache", key = "#liveGift.currencyType"),
		@CacheEvict(cacheNames = "LiveGiftCache", key = "#liveGift.id", condition = "#liveGift.id != null")
	})
	@ApiLog("新增或修改 直播礼物")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveGift")
	public R submit(@Valid @RequestBody LiveGift liveGift) {
		liveGift.setOperator(AuthUtil.getUserName());
		return R.status(liveGiftService.saveOrUpdate(liveGift));
	}


	/**
	 * 删除 直播礼物
	 */
    @ApiLog("删除 直播礼物")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveGiftService.removeByIds(Func.toLongList(ids)));
	}


}
