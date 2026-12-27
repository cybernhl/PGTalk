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
import org.springblade.im.excel.LiveRandomGiftPrizeExcelVo;
import org.springblade.im.live.entity.LiveRandomGiftPrize;
import org.springblade.im.live.vo.LiveRandomGiftPrizeVO;
import org.springblade.im.service.ILiveRandomGiftPrizeService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 直播隨機禮物奖品 控制器
 *
 * @author BladeX
 * @since 2022-11-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liverandomgiftprize")
@Api(value = "直播隨機禮物奖品", tags = "直播隨機禮物奖品接口")
public class LiveRandomGiftPrizeController extends BladeController {

	private final ILiveRandomGiftPrizeService liveRandomGiftPrizeService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRandomGiftPrize")
	public R<LiveRandomGiftPrize> detail(LiveRandomGiftPrize liveRandomGiftPrize) {
		LiveRandomGiftPrize detail = liveRandomGiftPrizeService.getOne(Condition.getQueryWrapper(liveRandomGiftPrize));
		return R.data(detail);
	}

	/**
	 * 分页 直播隨機禮物奖品
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveRandomGiftPrize")
	public R<IPage<LiveRandomGiftPrize>> list(LiveRandomGiftPrize liveRandomGiftPrize, Query query) {
		IPage<LiveRandomGiftPrize> pages = liveRandomGiftPrizeService.page(Condition.getPage(query), Condition.getQueryWrapper(liveRandomGiftPrize));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播隨機禮物奖品
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRandomGiftPrize")
	public R<IPage<LiveRandomGiftPrizeVO>> page(LiveRandomGiftPrizeVO liveRandomGiftPrize, Query query) {
		IPage<LiveRandomGiftPrizeVO> pages = liveRandomGiftPrizeService.selectLiveRandomGiftPrizePage(Condition.getPage(query), liveRandomGiftPrize);
		return R.data(pages);
	}

	/**
	 * 新增 直播隨機禮物奖品
	 */
    @ApiLog("新增 直播隨機禮物奖品")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveRandomGiftPrize")
	public R save(@Valid @RequestBody LiveRandomGiftPrize liveRandomGiftPrize) {
		return R.status(liveRandomGiftPrizeService.save(liveRandomGiftPrize));
	}

	/**
	 * 修改 直播隨機禮物奖品
	 */
    @ApiLog("修改 直播隨機禮物奖品")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveRandomGiftPrize")
	public R update(@Valid @RequestBody LiveRandomGiftPrize liveRandomGiftPrize) {
		return R.status(liveRandomGiftPrizeService.updateById(liveRandomGiftPrize));
	}

	/**
	 * 新增或修改 直播隨機禮物奖品
	 */
    @ApiLog("新增或修改 直播隨機禮物奖品")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveRandomGiftPrize")
	public R submit(@Valid @RequestBody LiveRandomGiftPrize liveRandomGiftPrize) {
		return R.status(liveRandomGiftPrizeService.saveOrUpdate(liveRandomGiftPrize));
	}


	/**
	 * 删除 直播隨機禮物奖品
	 */
    @ApiLog("删除 直播隨機禮物奖品")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveRandomGiftPrizeService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播隨機禮物奖品
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveRandomGiftPrize")
    public void export(LiveRandomGiftPrize liveRandomGiftPrize, HttpServletResponse response) {
        List<LiveRandomGiftPrizeExcelVo> list = liveRandomGiftPrizeService.exportLiveRandomGiftPrize(liveRandomGiftPrize);
        ExcelUtil.export(response, "直播隨機禮物奖品" + DateUtil.time(), "直播隨機禮物奖品", list, LiveRandomGiftPrizeExcelVo.class);
    }

}
