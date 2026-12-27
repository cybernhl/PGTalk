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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveKick;
import org.springblade.im.live.vo.LiveKickVO;
import org.springblade.im.service.ILiveKickService;
import org.springblade.im.util.AgoraUtil;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 直播踢人 控制器
 *
 * @author BladeX
 * @since 2021-01-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livekick")
@Api(value = "直播踢人", tags = "直播踢人接口")
public class LiveKickController extends BladeController {

	private final ILiveKickService liveKickService;

	private final AgoraUtil agoraUtil;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveKick")
	public R<LiveKick> detail(LiveKick liveKick) {
		LiveKick detail = liveKickService.getOne(Condition.getQueryWrapper(liveKick));
		return R.data(detail);
	}

	/**
	 * 分页 直播踢人
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveKick")
	public R<IPage<LiveKick>> list(LiveKick liveKick, Query query) {
		IPage<LiveKick> pages = liveKickService.page(Condition.getPage(query), Condition.getQueryWrapper(liveKick));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播踢人
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "直播踢人列表", notes = "传入liveKick")
	public R<IPage<LiveKickVO>> page(@ApiIgnore @RequestParam Map<String, Object> liveKick, Query query) {
		IPage<LiveKickVO> pages = liveKickService.selectLiveKickPage(Condition.getPage(query), liveKick);
		return R.data(pages);
	}

	/**
	 * 新增 直播踢人
	 */
    @ApiLog("新增 直播踢人")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveKick")
	public R save(@Valid @RequestBody LiveKick liveKick) {
		return R.status(liveKickService.save(liveKick));
	}

	/**
	 * 修改 直播踢人
	 */
    @ApiLog("修改 直播踢人")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveKick")
	public R update(@Valid @RequestBody LiveKick liveKick) {
		return R.status(liveKickService.updateById(liveKick));
	}

	/**
	 * 新增或修改 直播踢人
	 */
    @ApiLog("新增或修改 直播踢人")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveKick")
	public R submit(@Valid @RequestBody LiveKick liveKick) {
		return R.status(liveKickService.saveOrUpdate(liveKick));
	}


	/**
	 * 删除 直播踢人
	 */
    @ApiLog("删除 直播踢人")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入id")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String id) {
		LiveKick kick = liveKickService.getById(id);
		if (Func.isEmpty(kick)) {
			return R.fail("操作失敗");
		}
		agoraUtil.cancelKicking(kick.getRuleId());
		return R.status(liveKickService.removeById(id));
	}


}
