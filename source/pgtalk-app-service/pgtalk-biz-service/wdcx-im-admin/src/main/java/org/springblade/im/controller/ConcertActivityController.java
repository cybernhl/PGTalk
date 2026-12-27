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
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertActivityDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.vo.ConcertActivityVO;
import org.springblade.im.excel.ConcertActivityExcelVo;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.IConcertActivityService;
import org.springblade.im.service.ILiveUserService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 演唱會活動 控制器
 *
 * @author BladeX
 * @since 2022-02-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/concertactivity")
@Api(value = "演唱會活動", tags = "演唱會活動接口")
public class ConcertActivityController extends BladeController {

	private final IConcertActivityService concertActivityService;

	private final ILiveUserService liveUserService;

	private final IBusinessService businessService;

	private final IUserService iUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入schoolConcertActivity")
	public R<ConcertActivityVO> detail(ConcertActivity schoolConcertActivity) {
		ConcertActivityVO detail = concertActivityService.detail(schoolConcertActivity);
		return R.data(detail);
	}

	/**
	 * 分页 演唱會活動
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入schoolConcertActivity")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "activity_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "activity_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "type_equal", value = "活動類型", paramType = "query", dataType = "int"),
	})
	public R<IPage<ConcertActivity>> list(@RequestParam Map<String, Object>schoolConcertActivity, Query query) {
		IPage<ConcertActivity> pages = concertActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(schoolConcertActivity,ConcertActivity.class)
			.lambda().orderByAsc(ConcertActivity::getSort).orderByDesc(ConcertActivity::getActivityDate));
		return R.data(pages);
	}

	/**
	 * 自定义分页 演唱會活動
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入schoolConcertActivity")
	public R<IPage<ConcertActivityVO>> page(ConcertActivityVO schoolConcertActivity, Query query) {
		IPage<ConcertActivityVO> pages = concertActivityService.selectConcertActivityPage(Condition.getPage(query), schoolConcertActivity);
		return R.data(pages);
	}

	/**
	 * 新增 演唱會活動
	 */
    @ApiLog("新增 演唱會活動")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入schoolConcertActivity")
	public R save(@Valid @RequestBody ConcertActivityDTO activityDTO) {
		return R.status(concertActivityService.saveConcertTicket(activityDTO));
	}

	/**
	 * 修改 演唱會活動
	 */
	@CacheEvict(cacheNames = "ConcertScheduleCache", key = "#activityDTO.id")
    @ApiLog("修改 演唱會活動")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入schoolConcertActivity")
	public R update(@Valid @RequestBody ConcertActivityDTO activityDTO) {
		return R.status(concertActivityService.updateConcertTicket(activityDTO));
	}

	/**
	 * 新增或修改 演唱會活動
	 */
    @ApiLog("新增或修改 演唱會活動")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入schoolConcertActivity")
	public R submit(@Valid @RequestBody ConcertActivityDTO activityDTO) {
		R checkParticipant = checkParticipant(String.valueOf(activityDTO.getBusinessId()));
		if (!checkParticipant.isSuccess()){
			return checkParticipant;
		}
		R checkWicketUserId = checkWicketUserId(activityDTO.getWicketUser());
		if (!checkWicketUserId.isSuccess()){
			return checkWicketUserId;
		}
		if (activityDTO.getAnchorId() !=null && activityDTO.getAnchorId() >0 ){
			R checkAnchorId = checkAnchorId(String.valueOf(activityDTO.getAnchorId()));
			if (!checkAnchorId.isSuccess()){
				return checkAnchorId;
			}
		}
		return R.status(concertActivityService.submitConcertTicket(activityDTO));
	}


	/**
	 * 删除 演唱會活動
	 */
    @ApiLog("删除 演唱會活動")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(concertActivityService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 演唱會活動
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入schoolConcertActivity")
    public void export(ConcertActivity schoolConcertActivity, HttpServletResponse response) {
        List<ConcertActivityExcelVo> list = concertActivityService.exportConcertActivity(schoolConcertActivity);
        ExcelUtil.export(response, "演唱會活動" + DateUtil.time(), "演唱會活動", list, ConcertActivityExcelVo.class);
    }

	/**
	 * 大型演唱會編輯详情
	 */
	@GetMapping("/bigConcertDetail")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "大型演唱會編輯详情", notes = "concertActivity")
	public R<ConcertActivityVO> bigConcertDetail(ConcertActivity concertActivity) {
		ConcertActivityVO detail = concertActivityService.BigConcertDetail(concertActivity);
		return R.data(detail);
	}


    public R checkAnchorId(String anchorId){
		List<Long> anchorIds = Func.toLongList(anchorId);
		List<Long> list = liveUserService.lambdaQuery().in(LiveUser::getUserId, anchorIds).eq(LiveUser::getAuditStatus, 1).list().stream().map(LiveUser::getUserId).collect(Collectors.toList());
		if (list.size() == 0){
			return R.fail(anchorId +"此用戶ID非主播ID或非正常的主播ID");
		}
		List<Long> doesNotExist = anchorIds.stream().filter(item -> !list.contains(item)).distinct().collect(Collectors.toList());
		if (doesNotExist.size() >0){
			return R.fail(Func.join(doesNotExist) + "此用戶ID非主播ID或非正常的主播ID");
		}
		return R.status(true);
	}


	public R checkParticipant(String participant) {
		List<Long> userIds = Func.toLongList(participant);
		List<Long> list = businessService.lambdaQuery().in(Business::getUserId, userIds).eq(Business::getStatus, IsEnable.enabled.getCode()).list().stream().map(Business::getUserId).collect(Collectors.toList());
		if (list.size() == 0) {
			return R.fail(participant + "此用戶ID非商家或非正確的用戶ID");
		}
		List<Long> doesNotExist = userIds.stream().filter(item -> !list.contains(item)).distinct().collect(Collectors.toList());
		if (doesNotExist.size() > 0) {
			return R.fail(Func.join(doesNotExist) + "此用戶ID非商家或非正確的用戶ID");
		}
		return R.status(true);
	}

	public R checkWicketUserId(String wicketUserId){
		List<Long> wicketUserIds = Func.toLongList(wicketUserId);
		List<Long> list = iUserService.lambdaQuery().in(ImUser::getId, wicketUserIds).eq(ImUser::getStatus, 1).list().stream().map(ImUser::getId).collect(Collectors.toList());
		if (list.size() == 0){
			return R.fail(wicketUserId + "此用戶ID非PGTalk用戶或非正確的用戶ID");
		}
		List<Long> doesNotExist = wicketUserIds.stream().filter(item -> !list.contains(item)).distinct().collect(Collectors.toList());
		if (doesNotExist.size() >0){
			return R.fail(Func.join(doesNotExist) + "此用戶ID非PGTalk用戶或非正確的用戶ID");
		}
		return R.status(true);
	}
}
