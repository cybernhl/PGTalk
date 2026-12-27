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
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.VoiceChatPayTemplate;
import org.springblade.im.live.vo.VoiceChatPayTemplateVO;
import org.springblade.im.service.IVoiceChatPayTemplateService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 收费列表 控制器
 *
 * @author BladeX
 * @since 2021-03-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/voicechatpaytemplate")
@Api(value = "收费列表", tags = "声聊收费列表接口")
public class VoiceChatPayTemplateController extends BladeController {

	private final IVoiceChatPayTemplateService voiceChatPayTemplateService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入voiceChatPayTemplate")
	public R<VoiceChatPayTemplate> detail(VoiceChatPayTemplate voiceChatPayTemplate) {
		VoiceChatPayTemplate detail = voiceChatPayTemplateService.getOne(Condition.getQueryWrapper(voiceChatPayTemplate));
		return R.data(detail);
	}

	/**
	 * 分页 收费列表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入voiceChatPayTemplate")
	public R<IPage<VoiceChatPayTemplate>> list(VoiceChatPayTemplate voiceChatPayTemplate, Query query) {
		IPage<VoiceChatPayTemplate> pages = voiceChatPayTemplateService.page(Condition.getPage(query), Condition.getQueryWrapper(voiceChatPayTemplate));
		return R.data(pages);
	}

	/**
	 * 自定义分页 收费列表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入voiceChatPayTemplate")
	public R<IPage<VoiceChatPayTemplateVO>> page(VoiceChatPayTemplateVO voiceChatPayTemplate, Query query) {
		IPage<VoiceChatPayTemplateVO> pages = voiceChatPayTemplateService.selectVoiceChatPayTemplatePage(Condition.getPage(query), voiceChatPayTemplate);
		return R.data(pages);
	}

	/**
	 * 新增 收费列表
	 */
    @ApiLog("新增 收费列表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入voiceChatPayTemplate")
	public R save(@Valid @RequestBody VoiceChatPayTemplate voiceChatPayTemplate) {
		return R.status(voiceChatPayTemplateService.save(voiceChatPayTemplate));
	}

	/**
	 * 修改 收费列表
	 */
    @ApiLog("修改 收费列表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入voiceChatPayTemplate")
	public R update(@Valid @RequestBody VoiceChatPayTemplate voiceChatPayTemplate) {
		return R.status(voiceChatPayTemplateService.updateById(voiceChatPayTemplate));
	}

	/**
	 * 新增或修改 收费列表
	 */
    @ApiLog("新增或修改 收费列表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入voiceChatPayTemplate")
	public R submit(@Valid @RequestBody VoiceChatPayTemplate voiceChatPayTemplate) {
		return R.status(voiceChatPayTemplateService.saveOrUpdate(voiceChatPayTemplate));
	}


	/**
	 * 删除 收费列表
	 */
    @ApiLog("删除 收费列表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(voiceChatPayTemplateService.removeByIds(Func.toLongList(ids)));
	}


}
