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
import org.springblade.im.excel.LiveRobotTalkTemplateExcelVo;
import org.springblade.im.live.entity.LiveRobotTalkTemplate;
import org.springblade.im.live.vo.LiveRobotTalkTemplateVO;
import org.springblade.im.service.ILiveRobotTalkTemplateService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播機器人對話模板 控制器
 *
 * @author BladeX
 * @since 2022-06-08
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liverobottalktemplate")
@Api(value = "直播機器人對話模板", tags = "直播機器人對話模板接口")
public class LiveRobotTalkTemplateController extends BladeController {

	private final ILiveRobotTalkTemplateService liveRobotTalkTemplateService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRobotTalkTemplate")
	public R<LiveRobotTalkTemplate> detail(LiveRobotTalkTemplate liveRobotTalkTemplate) {
		LiveRobotTalkTemplate detail = liveRobotTalkTemplateService.getOne(Condition.getQueryWrapper(liveRobotTalkTemplate));
		return R.data(detail);
	}

	/**
	 * 分页 直播機器人對話模板
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播機器人對話模板列表", notes = "传入liveRobotTalkTemplate")
	public R<IPage<LiveRobotTalkTemplate>> list(@ApiIgnore @RequestParam Map<String, Object> liveRobotTalkTemplate, Query query) {
		IPage<LiveRobotTalkTemplate> pages = liveRobotTalkTemplateService.page(Condition.getPage(query), Condition.getQueryWrapper(liveRobotTalkTemplate, LiveRobotTalkTemplate.class)
			.lambda().orderByDesc(LiveRobotTalkTemplate::getCreateTime)
		);
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播機器人對話模板
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRobotTalkTemplate")
	public R<IPage<LiveRobotTalkTemplateVO>> page(LiveRobotTalkTemplateVO liveRobotTalkTemplate, Query query) {
		IPage<LiveRobotTalkTemplateVO> pages = liveRobotTalkTemplateService.selectLiveRobotTalkTemplatePage(Condition.getPage(query), liveRobotTalkTemplate);
		return R.data(pages);
	}

	/**
	 * 新增 直播機器人對話模板
	 */
    @ApiLog("新增 直播機器人對話模板")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveRobotTalkTemplate")
	public R save(@Valid @RequestBody LiveRobotTalkTemplate liveRobotTalkTemplate) {
		return R.status(liveRobotTalkTemplateService.save(liveRobotTalkTemplate));
	}

	/**
	 * 修改 直播機器人對話模板
	 */
    @ApiLog("修改 直播機器人對話模板")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveRobotTalkTemplate")
	public R update(@Valid @RequestBody LiveRobotTalkTemplate liveRobotTalkTemplate) {
		return R.status(liveRobotTalkTemplateService.updateById(liveRobotTalkTemplate));
	}

	/**
	 * 新增或修改 直播機器人對話模板
	 */
    @ApiLog("新增或修改 直播機器人對話模板")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveRobotTalkTemplate")
	public R submit(@Valid @RequestBody LiveRobotTalkTemplate liveRobotTalkTemplate) {
		return R.status(liveRobotTalkTemplateService.saveOrUpdate(liveRobotTalkTemplate));
	}


	/**
	 * 删除 直播機器人對話模板
	 */
    @ApiLog("删除 直播機器人對話模板")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveRobotTalkTemplateService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播機器人對話模板
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveRobotTalkTemplate")
    public void export(LiveRobotTalkTemplate liveRobotTalkTemplate, HttpServletResponse response) {
        List<LiveRobotTalkTemplateExcelVo> list = liveRobotTalkTemplateService.exportLiveRobotTalkTemplate(liveRobotTalkTemplate);
        ExcelUtil.export(response, "直播機器人對話模板" + DateUtil.time(), "直播機器人對話模板", list, LiveRobotTalkTemplateExcelVo.class);
    }

}
