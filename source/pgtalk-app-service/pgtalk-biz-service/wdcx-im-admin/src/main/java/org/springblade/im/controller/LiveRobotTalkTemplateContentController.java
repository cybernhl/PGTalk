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
import org.springblade.im.excel.LiveRobotTalkTemplateContentExcelVo;
import org.springblade.im.live.dto.LiveRobotTalkTemplateContentDTO;
import org.springblade.im.live.entity.LiveRobotTalkTemplateContent;
import org.springblade.im.live.vo.LiveRobotTalkTemplateContentVO;
import org.springblade.im.model.excel.RobotTalkTemplateContentExcelVo;
import org.springblade.im.service.ILiveRobotTalkTemplateContentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 直播機器人對話模板內容 控制器
 *
 * @author BladeX
 * @since 2022-06-08
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liverobottalktemplatecontent")
@Api(value = "直播機器人對話模板內容", tags = "直播機器人對話模板內容接口")
public class LiveRobotTalkTemplateContentController extends BladeController {

	private final ILiveRobotTalkTemplateContentService liveRobotTalkTemplateContentService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRobotTalkTemplateContent")
	public R<LiveRobotTalkTemplateContent> detail(LiveRobotTalkTemplateContent liveRobotTalkTemplateContent) {
		LiveRobotTalkTemplateContent detail = liveRobotTalkTemplateContentService.getOne(Condition.getQueryWrapper(liveRobotTalkTemplateContent));
		return R.data(detail);
	}

	/**
	 * 分页 直播機器人對話模板內容
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播機器人對話模板內容列表", notes = "传入liveRobotTalkTemplateContent")
	public R<IPage<LiveRobotTalkTemplateContent>> list(@ApiIgnore @RequestParam Map<String, Object> liveRobotTalkTemplateContent, Query query) {
		IPage<LiveRobotTalkTemplateContent> pages = liveRobotTalkTemplateContentService.page(Condition.getPage(query), Condition.getQueryWrapper(liveRobotTalkTemplateContent, LiveRobotTalkTemplateContent.class)
			.lambda().orderByAsc(LiveRobotTalkTemplateContent::getOrderNum));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播機器人對話模板內容
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRobotTalkTemplateContent")
	public R<IPage<LiveRobotTalkTemplateContentVO>> page(LiveRobotTalkTemplateContentVO liveRobotTalkTemplateContent, Query query) {
		IPage<LiveRobotTalkTemplateContentVO> pages = liveRobotTalkTemplateContentService.selectLiveRobotTalkTemplateContentPage(Condition.getPage(query), liveRobotTalkTemplateContent);
		return R.data(pages);
	}

	/**
	 * 新增 直播機器人對話模板內容
	 */
    @ApiLog("插入直播機器人對話模板內容")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "插入直播機器人對話模板內容", notes = "传入liveRobotTalkTemplateContent")
	public R save(@Valid @RequestBody LiveRobotTalkTemplateContentDTO liveRobotTalkTemplateContent) {
		return R.status(liveRobotTalkTemplateContentService.insertTalkTemplateContent(liveRobotTalkTemplateContent));
	}

	/**
	 * 修改 直播機器人對話模板內容
	 */
    @ApiLog("更新直播機器人對話模板內容")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "更新直播機器人對話模板內容", notes = "传入liveRobotTalkTemplateContent")
	public R update(@Valid @RequestBody LiveRobotTalkTemplateContent liveRobotTalkTemplateContent) {
		boolean flag = liveRobotTalkTemplateContentService.updateById(liveRobotTalkTemplateContent);
		if (flag) {
			liveRobotTalkTemplateContentService.updateTalkTemplateContentRoleNum(liveRobotTalkTemplateContent.getTemplateId());
		}
		return R.status(flag);
	}

	/**
	 * 删除 直播機器人對話模板內容
	 */
    @ApiLog("删除 直播機器人對話模板內容")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids,
					@ApiParam(value = "模板ID", required = true) @RequestParam Long templateId) {
		boolean flag = liveRobotTalkTemplateContentService.removeByIds(Func.toLongList(ids));
		if (flag) {
			liveRobotTalkTemplateContentService.updateTalkTemplateContentRoleNum(templateId);
		}
		return R.status(flag);
	}

    /**
     * 导出 直播機器人對話模板內容
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveRobotTalkTemplateContent")
    public void export(LiveRobotTalkTemplateContent liveRobotTalkTemplateContent, HttpServletResponse response) {
        List<LiveRobotTalkTemplateContentExcelVo> list = liveRobotTalkTemplateContentService.exportLiveRobotTalkTemplateContent(liveRobotTalkTemplateContent);
        ExcelUtil.export(response, "直播機器人對話模板內容" + DateUtil.time(), "直播機器人對話模板內容", list, LiveRobotTalkTemplateContentExcelVo.class);
    }


	/**
	 * 導入 直播機器人對話模板內容
	 * @param file
	 * @return
	 */
	@PostMapping("/import")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "導入直播機器人對話模板內容", notes = "传入excel")
	public R importRobotTalkTemplateContent(@RequestParam Long templateId, MultipartFile file) {
		List<RobotTalkTemplateContentExcelVo> excelVos = ExcelUtil.read(file, RobotTalkTemplateContentExcelVo.class);
		return R.status(liveRobotTalkTemplateContentService.importRobotTalkTemplateContent(templateId, excelVos));
	}

	/**
	 * 导出模板
	 */
	@GetMapping("/exportTemplate")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "导出模板")
	public void exportTemplate(HttpServletResponse response) {
		List<RobotTalkTemplateContentExcelVo> list = new ArrayList<>();
		ExcelUtil.export(response, "直播機器人對話模板", "直播機器人對話模板", list, RobotTalkTemplateContentExcelVo.class);
	}

}
