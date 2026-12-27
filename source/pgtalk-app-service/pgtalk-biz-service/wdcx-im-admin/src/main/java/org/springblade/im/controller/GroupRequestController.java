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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.GroupRequestExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.group.entity.GroupRequest;
import org.springblade.im.group.vo.GroupRequestVO;
import org.springblade.im.service.IGroupRequestService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 群組邀請記錄 控制器
 *
 * @author BladeX
 * @since 2022-10-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/grouprequest")
@Api(value = "群組邀請記錄", tags = "群組邀請記錄接口")
public class GroupRequestController extends BladeController {

	private final IGroupRequestService groupRequestService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入groupRequest")
	public R<GroupRequest> detail(GroupRequest groupRequest) {
		GroupRequest detail = groupRequestService.getOne(Condition.getQueryWrapper(groupRequest));
		return R.data(detail);
	}

	/**
	 * 分页 群組邀請記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入groupRequest")
	public R<IPage<GroupRequest>> list(GroupRequest groupRequest, Query query) {
		IPage<GroupRequest> pages = groupRequestService.page(Condition.getPage(query), Condition.getQueryWrapper(groupRequest));
		return R.data(pages);
	}

	/**
	 * 自定义分页 群組邀請記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入groupRequest")
	public R<IPage<GroupRequestVO>> page(GroupRequestVO groupRequest, Query query) {
		IPage<GroupRequestVO> pages = groupRequestService.selectGroupRequestPage(Condition.getPage(query), groupRequest);
		return R.data(pages);
	}

	/**
	 * 新增 群組邀請記錄
	 */
    @ApiLog("新增 群組邀請記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入groupRequest")
	public R save(@Valid @RequestBody GroupRequest groupRequest) {
		return R.status(groupRequestService.save(groupRequest));
	}

	/**
	 * 修改 群組邀請記錄
	 */
    @ApiLog("修改 群組邀請記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入groupRequest")
	public R update(@Valid @RequestBody GroupRequest groupRequest) {
		return R.status(groupRequestService.updateById(groupRequest));
	}

	/**
	 * 新增或修改 群組邀請記錄
	 */
    @ApiLog("新增或修改 群組邀請記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入groupRequest")
	public R submit(@Valid @RequestBody GroupRequest groupRequest) {
		return R.status(groupRequestService.saveOrUpdate(groupRequest));
	}


	/**
	 * 删除 群組邀請記錄
	 */
    @ApiLog("删除 群組邀請記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(groupRequestService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 群組邀請記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入groupRequest")
    public void export(GroupRequest groupRequest, HttpServletResponse response) {
        List<GroupRequestExcelVo> list = groupRequestService.exportGroupRequest(groupRequest);
        ExcelUtil.export(response, "群組邀請記錄" + DateUtil.time(), "群組邀請記錄", list, GroupRequestExcelVo.class);
    }

}
