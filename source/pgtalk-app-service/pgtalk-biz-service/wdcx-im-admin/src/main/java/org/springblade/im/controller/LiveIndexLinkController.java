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
import io.swagger.annotations.*;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveIndexLinkExcelVo;
import org.springblade.im.live.entity.LiveIndexLink;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.vo.LiveIndexLinkVO;
import org.springblade.im.service.ILiveIndexLinkService;
import org.springblade.im.service.ILiveUserService;
import org.springblade.im.user.entity.Business;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 直播首頁Live連接 控制器
 *
 * @author BladeX
 * @since 2022-03-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveindexlink")
@Api(value = "直播首頁Live連接", tags = "直播首頁Live連接接口")
public class LiveIndexLinkController extends BladeController {

	private final ILiveIndexLinkService liveIndexLinkService;

	private final ILiveUserService liveUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveIndexLink")
	public R<LiveIndexLink> detail(LiveIndexLink liveIndexLink) {
		LiveIndexLink detail = liveIndexLinkService.getOne(Condition.getQueryWrapper(liveIndexLink));
		return R.data(detail);
	}

	/**
	 * 分页 直播首頁Live連接
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveIndexLink")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "anchorId_equal", value = "主播id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
	})
	public R<IPage<LiveIndexLink>> list(@RequestParam Map<String, Object>liveIndexLink, Query query) {
		IPage<LiveIndexLink> pages = liveIndexLinkService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveIndexLink,LiveIndexLink.class).lambda().orderByDesc(LiveIndexLink::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播首頁Live連接
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveIndexLink")
	public R<IPage<LiveIndexLinkVO>> page(LiveIndexLinkVO liveIndexLink, Query query) {
		IPage<LiveIndexLinkVO> pages = liveIndexLinkService.selectLiveIndexLinkPage(Condition.getPage(query), liveIndexLink);
		return R.data(pages);
	}

	/**
	 * 新增 直播首頁Live連接
	 */
	@CacheEvict(cacheNames = "LiveIndexLinkCache", key = "'live'")
    @ApiLog("新增 直播首頁Live連接")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveIndexLink")
	public R save(@Valid @RequestBody LiveIndexLink liveIndexLink) {
		R checkAnchorId = checkAnchorId(String.valueOf(liveIndexLink.getAnchorId()));
		if (!checkAnchorId.isSuccess()){
			return checkAnchorId;
		}
		liveIndexLink.setCreateTime(LocalDateTime.now());
		liveIndexLink.setUpdateTime(LocalDateTime.now());
		liveIndexLink.setOperator(AuthUtil.getUserName());
		return R.status(liveIndexLinkService.save(liveIndexLink));
	}

	/**
	 * 修改 直播首頁Live連接
	 */
	@CacheEvict(cacheNames = "LiveIndexLinkCache", key = "'live'")
    @ApiLog("修改 直播首頁Live連接")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveIndexLink")
	public R update(@Valid @RequestBody LiveIndexLink liveIndexLink) {
		return R.status(liveIndexLinkService.updateById(liveIndexLink));
	}

	/**
	 * 新增或修改 直播首頁Live連接
	 */
	@CacheEvict(cacheNames = "LiveIndexLinkCache", key = "'live'")
    @ApiLog("新增或修改 直播首頁Live連接")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveIndexLink")
	public R submit(@Valid @RequestBody LiveIndexLink liveIndexLink) {
		return R.status(liveIndexLinkService.saveOrUpdate(liveIndexLink));
	}


	/**
	 * 删除 直播首頁Live連接
	 */
    @ApiLog("删除 直播首頁Live連接")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveIndexLinkService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播首頁Live連接
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveIndexLink")
    public void export(LiveIndexLink liveIndexLink, HttpServletResponse response) {
        List<LiveIndexLinkExcelVo> list = liveIndexLinkService.exportLiveIndexLink(liveIndexLink);
        ExcelUtil.export(response, "直播首頁Live連接" + DateUtil.time(), "直播首頁Live連接", list, LiveIndexLinkExcelVo.class);
    }

	public R checkAnchorId(String anchorId) {
		long aLong = Func.toLong(anchorId);
		LiveUser liveUser = liveUserService.lambdaQuery().eq(LiveUser::getUserId, aLong).eq(LiveUser::getAuditStatus, 1).one();
		if (liveUser == null){
			return R.fail("此用戶ID非主播ID或非正確的用戶ID");
		}
		return R.status(true);
	}

}
