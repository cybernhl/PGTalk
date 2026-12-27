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
import org.springblade.common.cache.live.LiveActivityGiftCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveActivityGiftExcelVo;
import org.springblade.im.live.entity.LiveActivityGift;
import org.springblade.im.live.vo.LiveActivityGiftVO;
import org.springblade.im.service.ILiveActivityGiftService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播活動禮物 控制器
 *
 * @author BladeX
 * @since 2022-12-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveactivitygift")
@Api(value = "直播活動禮物", tags = "直播活動禮物接口")
public class LiveActivityGiftController extends BladeController {

	private final ILiveActivityGiftService liveActivityGiftService;

	private final LiveActivityGiftCacheManager liveActivityGiftCacheManager;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveActivityGift")
	public R<LiveActivityGift> detail(LiveActivityGift liveActivityGift) {
		LiveActivityGift detail = liveActivityGiftService.getOne(Condition.getQueryWrapper(liveActivityGift));
		return R.data(detail);
	}

	/**
	 * 分页 直播活動禮物
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播活動禮物", notes = "传入liveActivityGift")
	public R<IPage<LiveActivityGift>> list(@ApiIgnore @RequestParam Map<String, Object> liveActivityGift, Query query) {
		IPage<LiveActivityGift> pages = liveActivityGiftService.page(Condition.getPage(query), Condition.getQueryWrapper(liveActivityGift, LiveActivityGift.class));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播活動禮物
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveActivityGift")
	public R<IPage<LiveActivityGiftVO>> page(LiveActivityGiftVO liveActivityGift, Query query) {
		IPage<LiveActivityGiftVO> pages = liveActivityGiftService.selectLiveActivityGiftPage(Condition.getPage(query), liveActivityGift);
		return R.data(pages);
	}

	/**
	 * 新增 直播活動禮物
	 */
	@CacheEvict(cacheNames = "LiveActivityGiftListCache", key = "#liveActivityGift.activityId")
    @ApiLog("新增 直播活動禮物")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveActivityGift")
	public R save(@Valid @RequestBody LiveActivityGift liveActivityGift) {
		return R.status(liveActivityGiftService.save(liveActivityGift));
	}

	/**
	 * 修改 直播活動禮物
	 */
	@Caching(evict = {
			@CacheEvict(cacheNames = "LiveActivityGiftListCache", key = "#liveActivityGift.activityId"),
			@CacheEvict(cacheNames = "LiveActivityGiftCache", key = "#liveActivityGift.id")
	})
    @ApiLog("修改 直播活動禮物")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "傳入id, status, activityId")
	public R update(@Valid @RequestBody LiveActivityGift liveActivityGift) {
		boolean flag = liveActivityGiftService.updateById(liveActivityGift);
		if (flag) {
			// 下架重置抽獎記錄
			if (!IsEnable.isEnable(liveActivityGift.getStatus())) {
				liveActivityGiftCacheManager.delLiveActivityGiftPrizeLotteryRecord(liveActivityGift.getId());
			}
		}
		return R.status(flag);
	}

	/**
	 * 新增或修改 直播活動禮物
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "LiveActivityGiftListCache", key = "#liveActivityGift.activityId"),
		@CacheEvict(cacheNames = "LiveActivityGiftCache", key = "#liveActivityGift.id", condition = "#liveActivityGift.id != null")
	})
    @ApiLog("新增或修改 直播活動禮物")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveActivityGift")
	public R submit(@Valid @RequestBody LiveActivityGift liveActivityGift) {
		boolean flag = liveActivityGiftService.saveOrUpdate(liveActivityGift);
		if (flag && Func.isNotEmpty(liveActivityGift.getId())) {
			// 下架重置抽獎記錄
			if (!IsEnable.isEnable(liveActivityGift.getStatus())) {
				liveActivityGiftCacheManager.delLiveActivityGiftPrizeLotteryRecord(liveActivityGift.getId());
			}
		}
		return R.status(flag);
	}


	/**
	 * 删除 直播活動禮物
	 */
    @ApiLog("删除 直播活動禮物")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveActivityGiftService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播活動禮物
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveActivityGift")
    public void export(LiveActivityGift liveActivityGift, HttpServletResponse response) {
        List<LiveActivityGiftExcelVo> list = liveActivityGiftService.exportLiveActivityGift(liveActivityGift);
        ExcelUtil.export(response, "直播活動禮物" + DateUtil.time(), "直播活動禮物", list, LiveActivityGiftExcelVo.class);
    }

}
