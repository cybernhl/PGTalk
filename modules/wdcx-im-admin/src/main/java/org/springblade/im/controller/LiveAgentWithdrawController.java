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
import org.springblade.im.live.entity.LiveAgentWithdraw;
import org.springblade.im.live.vo.LiveAgentWithdrawDetailVO;
import org.springblade.im.live.vo.LiveAgentWithdrawVO;
import org.springblade.im.model.excel.LiveAgentWithdrawAdminExcelVo;
import org.springblade.im.model.excel.LiveAgentWithdrawDetailExcelVo;
import org.springblade.im.model.vo.WithdrawDetailDTO;
import org.springblade.im.service.ILiveAgentWithdrawService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 直播声聊代理商提现 控制器
 *
 * @author BladeX
 * @since 2021-06-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveagentwithdraw")
@Api(value = "直播声聊代理商提现", tags = "直播声聊代理商提现接口")
public class LiveAgentWithdrawController extends BladeController {

	private final ILiveAgentWithdrawService liveAgentWithdrawService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveAgentWithdraw")
	public R<LiveAgentWithdraw> detail(LiveAgentWithdraw liveAgentWithdraw) {
		LiveAgentWithdraw detail = liveAgentWithdrawService.getOne(Condition.getQueryWrapper(liveAgentWithdraw));
		return R.data(detail);
	}

	/**
	 * 分页 直播声聊代理商提现
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播声聊代理商提现", notes = "传入liveAgentWithdraw")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态 0 待审核 1 审核成功 2 审核失败 3 结算已完成", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "withdrawType_equal", value = "提现类型 0 直播 1 声聊", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "checkoutPeriod_equal", value = "结算类型 1 每周 2 每半月 3 每月", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "id", value = "结算单号", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveAgentWithdraw>> list(@ApiIgnore @RequestParam Map<String, Object>  liveAgentWithdraw, Query query) {
		IPage<LiveAgentWithdraw> pages = liveAgentWithdrawService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveAgentWithdraw, LiveAgentWithdraw.class).lambda().orderByDesc(LiveAgentWithdraw::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播声聊代理商提现
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveAgentWithdraw")
	public R<IPage<LiveAgentWithdrawVO>> page(@ApiIgnore @RequestParam Map<String, Object> liveAgentWithdraw, Query query) {
		IPage<LiveAgentWithdrawVO> pages = liveAgentWithdrawService.selectLiveAgentWithdrawPage(Condition.getPage(query),
			Condition.getQueryWrapper(liveAgentWithdraw, LiveAgentWithdraw.class).lambda().orderByDesc(LiveAgentWithdraw::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 新增 直播声聊代理商提现
	 */
    @ApiLog("新增 直播声聊代理商提现")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveAgentWithdraw")
	public R save(@Valid @RequestBody LiveAgentWithdraw liveAgentWithdraw) {
		return R.status(liveAgentWithdrawService.save(liveAgentWithdraw));
	}

	/**
	 * 修改 直播声聊代理商提现
	 */
    @ApiLog("直播声聊代理商提现标记已完成")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "直播声聊代理商提现标记已完成", notes = "传入liveAgentWithdraw")
	public R update(@Valid @RequestBody LiveAgentWithdraw liveAgentWithdraw) {
		liveAgentWithdraw.setCompleteTime(LocalDateTime.now());
		return R.status(liveAgentWithdrawService.updateById(liveAgentWithdraw));
	}

	/**
	 * 新增或修改 直播声聊代理商提现
	 */
    @ApiLog("直播声聊代理商提现立刻处理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "直播声聊代理商提现立刻处理", notes = "传入liveAgentWithdraw")
	public R submit(@Valid @RequestBody LiveAgentWithdraw liveAgentWithdraw) {
		return liveAgentWithdrawService.submit(liveAgentWithdraw);
	}


	/**
	 * 删除 直播声聊代理商提现
	 */
    @ApiLog("删除 直播声聊代理商提现")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveAgentWithdrawService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/liveWithdrawDetailList/{withdrawType}")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "直播提现详情", notes = "传入liveWithdraw")
	public R<IPage<LiveAgentWithdrawDetailVO>> page(Query query, @PathVariable Integer withdrawType, WithdrawDetailDTO withdrawDetailDTO) {
		return R.data(liveAgentWithdrawService.selectWithdrawDetailList(Condition.getPage(query), withdrawType, withdrawDetailDTO));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "导出直播声聊代理商提现記錄", notes = "传入liveRoomRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态 0 待审核 1 审核成功 2 审核失败 3 结算已完成", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "withdrawType_equal", value = "提现类型 0 直播 1 声聊", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "checkoutPeriod_equal", value = "结算类型 1 每周 2 每半月 3 每月", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "id", value = "结算单号", paramType = "query", dataType = "string"),
	})
	public void export(@ApiIgnore @RequestParam Map<String, Object>  liveAgentWithdraw, HttpServletResponse response) {
		List<LiveAgentWithdrawAdminExcelVo> list = liveAgentWithdrawService.exportLiveAgentWithdrawAdmin(Condition.getQueryWrapper(liveAgentWithdraw, LiveAgentWithdraw.class)
			.lambda()
			.orderByDesc(LiveAgentWithdraw::getCreateTime));
		ExcelUtil.export(response, "代理結算報表" + DateUtil.time(), "代理結算報表", list, LiveAgentWithdrawAdminExcelVo.class);
	}

	@GetMapping("/liveWithdrawDetailExport/{withdrawType}")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "导出直播声聊代理商提现詳細記錄", notes = "传入liveRoomRecord")
	public void export(@PathVariable Integer withdrawType, WithdrawDetailDTO withdrawDetailDTO, HttpServletResponse response) {
		List<LiveAgentWithdrawDetailExcelVo> list = liveAgentWithdrawService.exportLiveAgentWithdrawDetail(withdrawType, withdrawDetailDTO);
		ExcelUtil.export(response, "結算報表詳細" + DateUtil.time(), "結算報表詳細", list, LiveAgentWithdrawDetailExcelVo.class);
	}
}
