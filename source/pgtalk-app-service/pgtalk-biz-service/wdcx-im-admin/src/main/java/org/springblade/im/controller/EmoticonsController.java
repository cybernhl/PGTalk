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
import org.springblade.im.service.IEmoticonsService;
import org.springblade.im.user.entity.Emoticons;
import org.springblade.im.user.vo.EmoticonsVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 *  表情 控制器
 *
 * @author BladeX
 * @since 2021-09-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/emoticons")
@Api(value = " 表情", tags = " 表情接口")
public class EmoticonsController extends BladeController {

	private final IEmoticonsService emoticonsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入emoticons")
	public R<Emoticons> detail(Emoticons emoticons) {
		Emoticons detail = emoticonsService.getOne(Condition.getQueryWrapper(emoticons));
		return R.data(detail);
	}

	/**
	 * 分页  表情
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入emoticons")
	public R<IPage<Emoticons>> list(Emoticons emoticons, Query query) {
		IPage<Emoticons> pages = emoticonsService.page(Condition.getPage(query), Condition.getQueryWrapper(emoticons).lambda().orderByAsc(Emoticons::getSort, Emoticons::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页  表情
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入emoticons")
	public R<IPage<EmoticonsVO>> page(EmoticonsVO emoticons, Query query) {
		IPage<EmoticonsVO> pages = emoticonsService.selectEmoticonsPage(Condition.getPage(query), emoticons);
		return R.data(pages);
	}

	/**
	 * 新增  表情
	 */
    @ApiLog("新增  表情")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入emoticons")
	public R save(@Valid @RequestBody Emoticons emoticons) {
		return R.status(emoticonsService.save(emoticons));
	}

	/**
	 * 修改  表情
	 */
    @ApiLog("修改  表情")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入emoticons")
	public R update(@Valid @RequestBody Emoticons emoticons) {
		return R.status(emoticonsService.updateById(emoticons));
	}

	/**
	 * 新增或修改  表情
	 */
    @ApiLog("新增或修改  表情")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入emoticons")
	public R submit(@Valid @RequestBody Emoticons emoticons) {
		return R.status(emoticonsService.saveOrUpdate(emoticons));
	}


	/**
	 * 删除  表情
	 */
    @ApiLog("删除  表情")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(emoticonsService.removeByIds(Func.toLongList(ids)));
	}
}
