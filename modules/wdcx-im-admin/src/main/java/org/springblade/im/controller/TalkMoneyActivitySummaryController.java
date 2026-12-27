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
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.im.service.ITalkMoneyActivityRecordService;
import org.springblade.im.activity.vo.ActivitySummaryTotalVO;
import org.springblade.im.activity.vo.TalkMoneyActivitySummaryVO;
import org.springframework.web.bind.annotation.*;

/**
 * TalkMoney活动记录 控制器
 *
 * @author BladeX
 * @since 2021-05-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/talkmoneyactivitysummary")
@Api(value = "TalkMoney奖励汇总", tags = "TalkMoney奖励汇总接口")
public class TalkMoneyActivitySummaryController extends BladeController {

	private final ITalkMoneyActivityRecordService talkMoneyActivityRecordService;


	/**
	 * 自定义分页 TalkMoney活动记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入talkMoneyActivityRecord")
	public R<IPage<TalkMoneyActivitySummaryVO>> page(TalkMoneyActivitySummaryVO talkMoneyActivitySummaryVO, Query query) {
		IPage<TalkMoneyActivitySummaryVO> pages = talkMoneyActivityRecordService.selectTalkMoneyActivitySummaryPage(Condition.getPage(query), talkMoneyActivitySummaryVO);
		return R.data(pages);
	}


	/**
	 * 奖励数汇总
	 */
	@GetMapping("/summary")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "奖励数汇总", notes = "")
	public R<ActivitySummaryTotalVO> summary() {
		ActivitySummaryTotalVO activitySummaryTotalVO = talkMoneyActivityRecordService.selectSummary();
		return R.data(activitySummaryTotalVO);
	}


}
