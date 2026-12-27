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
import org.springblade.common.cache.live.LiveRandomGiftCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveRandomGiftExcelVo;
import org.springblade.im.live.dto.LiveRandomGiftDTO;
import org.springblade.im.live.entity.LiveRandomGift;
import org.springblade.im.live.vo.LiveRandomGiftVO;
import org.springblade.im.service.ILiveRandomGiftService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播隨機禮物 控制器
 *
 * @author BladeX
 * @since 2022-11-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liverandomgift")
@Api(value = "直播隨機禮物", tags = "直播隨機禮物接口")
public class LiveRandomGiftController extends BladeController {

	private final ILiveRandomGiftService liveRandomGiftService;

	private final LiveRandomGiftCacheManager liveRandomGiftCacheManager;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRandomGift")
	public R<LiveRandomGiftVO> detail(LiveRandomGift liveRandomGift) {
		return R.data(liveRandomGiftService.detail(liveRandomGift));
	}

	/**
	 * 分页 直播隨機禮物
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播隨機禮物", notes = "传入liveRandomGift")
	public R<IPage<LiveRandomGift>> list(@ApiIgnore @RequestParam Map<String, Object> liveRandomGift, Query query) {
		IPage<LiveRandomGift> pages = liveRandomGiftService.page(Condition.getPage(query), Condition.getQueryWrapper(liveRandomGift, LiveRandomGift.class).lambda().orderByAsc(LiveRandomGift::getSort).orderByDesc(LiveRandomGift::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播隨機禮物
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRandomGift")
	public R<IPage<LiveRandomGiftVO>> page(LiveRandomGiftVO liveRandomGift, Query query) {
		IPage<LiveRandomGiftVO> pages = liveRandomGiftService.selectLiveRandomGiftPage(Condition.getPage(query), liveRandomGift);
		return R.data(pages);
	}

	/**
	 * 新增 直播隨機禮物
	 */
    @ApiLog("新增 直播隨機禮物")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveRandomGift")
	public R save(@Valid @RequestBody LiveRandomGift liveRandomGift) {
		return R.status(liveRandomGiftService.save(liveRandomGift));
	}

	/**
	 * 修改 直播隨機禮物
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "LiveRandomGiftCache", key = "#liveRandomGift.id"),
		@CacheEvict(cacheNames = "LiveRandomGiftPrizeCache", key = "#liveRandomGift.id", condition = "#liveRandomGift.status == 0")
	})
    @ApiLog("啟用/停用 直播隨機禮物")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "啟用/停用 直播隨機禮物", notes = "传入liveRandomGift")
	public R update(@Valid @RequestBody LiveRandomGift liveRandomGift) {
		boolean flag = liveRandomGiftService.updateById(liveRandomGift);
		if (flag) {
			// 下架重置抽獎記錄
			if (!IsEnable.isEnable(liveRandomGift.getStatus())) {
				liveRandomGiftCacheManager.delLiveRandomGiftPrizeLotteryRecord(liveRandomGift.getId());
			}
		}
		return R.status(flag);
	}

	/**
	 * 新增或修改 直播隨機禮物
	 */
	@CacheEvict(cacheNames = "LiveRandomGiftCache", key = "#liveRandomGift.id", condition = "#liveRandomGift.id != null")
	@ApiLog("新增或修改 直播隨機禮物")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveRandomGift")
	public R submit(@Valid @RequestBody LiveRandomGiftDTO liveRandomGift) {
		return R.status(liveRandomGiftService.submitLiveRandomGift(liveRandomGift));
	}


	/**
	 * 删除 直播隨機禮物
	 */
    @ApiLog("删除 直播隨機禮物")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveRandomGiftService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播隨機禮物
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveRandomGift")
    public void export(LiveRandomGift liveRandomGift, HttpServletResponse response) {
        List<LiveRandomGiftExcelVo> list = liveRandomGiftService.exportLiveRandomGift(liveRandomGift);
        ExcelUtil.export(response, "直播隨機禮物" + DateUtil.time(), "直播隨機禮物", list, LiveRandomGiftExcelVo.class);
    }

}
