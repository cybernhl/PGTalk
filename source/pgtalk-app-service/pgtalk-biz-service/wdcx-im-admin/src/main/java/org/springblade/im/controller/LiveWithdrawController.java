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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveWithdraw;
import org.springblade.im.service.ILiveWithdrawService;
import org.springblade.im.live.vo.LiveWithdrawVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 直播提现 控制器
 *
 * @author BladeX
 * @since 2021-01-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livewithdraw")
@Api(value = "直播提现", tags = "直播提现接口")
public class LiveWithdrawController extends BladeController {

	private final ILiveWithdrawService liveWithdrawService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveWithdraw")
	public R<LiveWithdraw> detail(LiveWithdraw liveWithdraw) {
		LiveWithdraw detail = liveWithdrawService.getOne(Condition.getQueryWrapper(liveWithdraw));
		return R.data(detail);
	}

	/**
	 * 分页 直播提现
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播提现列表", notes = "传入liveWithdraw")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "withdrawType_equal", value = "提现类型", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveWithdraw>> list(@ApiIgnore @RequestParam Map<String, Object> liveWithdraw, Query query) {
		IPage<LiveWithdraw> pages = liveWithdrawService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveWithdraw, LiveWithdraw.class).lambda().orderByDesc(LiveWithdraw::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播提现
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveWithdraw")
	public R<IPage<LiveWithdrawVO>> page(LiveWithdrawVO liveWithdraw, Query query) {
		IPage<LiveWithdrawVO> pages = liveWithdrawService.selectLiveWithdrawPage(Condition.getPage(query), liveWithdraw);
		return R.data(pages);
	}

	/**
	 * 新增 直播提现
	 */
    @ApiLog("新增 直播提现")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveWithdraw")
	public R save(@Valid @RequestBody LiveWithdraw liveWithdraw) {
		return R.status(liveWithdrawService.save(liveWithdraw));
	}

	/**
	 * 修改 直播提现
	 */
    @ApiLog("修改 直播提现")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveWithdraw")
	public R update(@Valid @RequestBody LiveWithdraw liveWithdraw) {
		return R.status(liveWithdrawService.updateById(liveWithdraw));
	}

	/**
	 * 新增或修改 直播提现
	 */
    @ApiLog("直播提现审核")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "直播提现审核", notes = "传入liveWithdraw")
	public R submit(@Valid @RequestBody LiveWithdraw liveWithdraw) {
    	liveWithdraw.setCompleteTime(LocalDateTime.now());
    	liveWithdraw.setOperator(AuthUtil.getUserName());
		return liveWithdrawService.submit(liveWithdraw);
	}


	/**
	 * 删除 直播提现
	 */
    @ApiLog("删除 直播提现")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveWithdrawService.removeByIds(Func.toLongList(ids)));
	}
}
