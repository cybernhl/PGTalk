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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertTicketVO;
import org.springblade.im.excel.ConcertTicketExcelVo;
import org.springblade.im.service.IConcertTicketService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 演唱會門票 控制器
 *
 * @author BladeX
 * @since 2022-02-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/concertticket")
@Api(value = "演唱會門票", tags = "演唱會門票接口")
public class ConcertTicketController extends BladeController {

	private final IConcertTicketService concertTicketService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入concertTicket")
	public R<ConcertTicket> detail(ConcertTicket concertTicket) {
		ConcertTicket detail = concertTicketService.getOne(Condition.getQueryWrapper(concertTicket));
		return R.data(detail);
	}

	/**
	 * 分页 演唱會門票
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入concertTicket")
	public R<IPage<ConcertTicket>> list(@RequestParam Map<String, Object>concertTicket, Query query) {
		IPage<ConcertTicket> pages = concertTicketService.page(Condition.getPage(query), Condition.getQueryWrapper(concertTicket,ConcertTicket.class).lambda().eq(ConcertTicket::getIsDeleted,0));
		return R.data(pages);
	}

	/**
	 * 自定义分页 演唱會門票
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入concertTicket")
	public R<IPage<ConcertTicketVO>> page(ConcertTicketVO concertTicket, Query query) {
		IPage<ConcertTicketVO> pages = concertTicketService.selectConcertTicketPage(Condition.getPage(query), concertTicket);
		return R.data(pages);
	}

	/**
	 * 新增 演唱會門票
	 */
    @ApiLog("新增 演唱會門票")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入concertTicket")
	public R save(@Valid @RequestBody ConcertTicket concertTicket) {
		return R.status(concertTicketService.save(concertTicket));
	}

	/**
	 * 修改 演唱會門票
	 */
    @ApiLog("修改 演唱會門票")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入concertTicket")
	public R update(@Valid @RequestBody ConcertTicket concertTicket) {
		return R.status(concertTicketService.updateById(concertTicket));
	}

	/**
	 * 新增或修改 演唱會門票
	 */
    @ApiLog("新增或修改 演唱會門票")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入concertTicket")
	public R submit(@Valid @RequestBody ConcertTicket concertTicket) {
		return R.status(concertTicketService.saveOrUpdate(concertTicket));
	}


	/**
	 * 删除 演唱會門票
	 */
    @ApiLog("删除演唱會門票信息")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除演唱會門票信息", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(concertTicketService.update(Wrappers.<ConcertTicket>lambdaUpdate().in(ConcertTicket::getId, Func.toLongList(ids)).set(ConcertTicket::getIsDeleted, YesNoEnum.是.getCode())));
	}


    /**
     * 导出 演唱會門票
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入concertTicket")
    public void export(ConcertTicket concertTicket, HttpServletResponse response) {
        List<ConcertTicketExcelVo> list = concertTicketService.exportConcertTicket(concertTicket);
        ExcelUtil.export(response, "演唱會門票" + DateUtil.time(), "演唱會門票", list, ConcertTicketExcelVo.class);
    }

	/**
	 * 大型演唱會場次票券详情
	 */
	@GetMapping("/bigDetail")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "場次票券详情", notes = "activityId,scheduleId")
	public R<IPage<ConcertTicketVO>> bigDetail(Query query,@RequestParam String activityId,@RequestParam String scheduleId) {
		return R.data(concertTicketService.getBigConcertTicketList(Condition.getPage(query),Func.toLong(activityId),Func.toLong(scheduleId)));
	}

}
