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
import org.springblade.common.cache.announcement.AnnouncementCacheManager;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.AnnouncementMuteExcelVo;
import org.springblade.im.operation.entity.AnnouncementMute;
import org.springblade.im.operation.vo.AnnouncementMuteVO;
import org.springblade.im.service.IAnnouncementMuteService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 公告勿擾 控制器
 *
 * @author BladeX
 * @since 2021-12-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("/announcementmute")
@Api(value = "公告勿擾", tags = "公告勿擾接口")
public class AnnouncementMuteController extends BladeController {

	private final IAnnouncementMuteService announcementMuteService;

	private final AnnouncementCacheManager announcementCacheManager;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入announcementMute")
	public R<AnnouncementMute> detail(AnnouncementMute announcementMute) {
		AnnouncementMute detail = announcementMuteService.getOne(Condition.getQueryWrapper(announcementMute));
		return R.data(detail);
	}

	/**
	 * 分页 公告勿擾
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入announcementMute")
	public R<IPage<AnnouncementMute>> list(AnnouncementMute announcementMute, Query query) {
		IPage<AnnouncementMute> pages = announcementMuteService.page(Condition.getPage(query), Condition.getQueryWrapper(announcementMute));
		return R.data(pages);
	}

	/**
	 * 自定义分页 公告勿擾
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入announcementMute")
	public R<IPage<AnnouncementMuteVO>> page(AnnouncementMuteVO announcementMute, Query query) {
		IPage<AnnouncementMuteVO> pages = announcementMuteService.selectAnnouncementMutePage(Condition.getPage(query), announcementMute);
		return R.data(pages);
	}

	/**
	 * 新增 公告勿擾
	 */
    @ApiLog("新增 公告勿擾")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入announcementMute")
	public R save(@Valid @RequestBody AnnouncementMute announcementMute) {
		return R.status(announcementMuteService.save(announcementMute));
	}

	/**
	 * 修改 公告勿擾
	 */
    @ApiLog("修改 公告勿擾")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入announcementMute")
	public R update(@Valid @RequestBody AnnouncementMute announcementMute) {
		return R.status(announcementMuteService.updateById(announcementMute));
	}

	/**
	 * 新增或修改 公告勿擾
	 */
    @ApiLog("新增或修改 公告勿擾")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入announcementMute")
	public R submit(@Valid @RequestBody AnnouncementMute announcementMute) {
		return R.status(announcementMuteService.saveOrUpdate(announcementMute));
	}


	/**
	 * 删除 公告勿擾
	 */
    @ApiLog("删除 公告勿擾")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(announcementMuteService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 公告勿擾
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入announcementMute")
    public void export(AnnouncementMute announcementMute, HttpServletResponse response) {
        List<AnnouncementMuteExcelVo> list = announcementMuteService.exportAnnouncementMute(announcementMute);
        ExcelUtil.export(response, "公告勿擾" + DateUtil.time(), "公告勿擾", list, AnnouncementMuteExcelVo.class);
    }

	@GetMapping("/initAnnouncementMuteStatus")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "初始化公告訂閱狀態")
	public R initAnnouncementMuteStatus() {
		List<AnnouncementMute> list = announcementMuteService.lambdaQuery().eq(AnnouncementMute::getMute, 2).list();
		list.stream().forEach(item -> {
			announcementCacheManager.updateAnnouncementSubscriptionStatus(item.getUserId(), item.getAnnouncementType(), true);
		});
		return R.status(true);
	}
}
