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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.activity.entity.TalkMoneyActivityRecord;
import org.springblade.im.activity.vo.ActivitySummaryTotalVO;
import org.springblade.im.activity.vo.TalkMoneyActivityRecordVO;
import org.springblade.im.activity.vo.TalkMoneyActivitySummaryVO;
import org.springblade.im.excel.TalkMoneyActivityRecordExcelVo;
import org.springblade.im.finance.enums.ActivityType;
import org.springblade.im.mapper.TalkMoneyActivityRecordMapper;
import org.springblade.im.service.ITalkMoneyActivityRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/**
 * TalkMoney活动记录 服务实现类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Service
public class TalkMoneyActivityRecordServiceImpl extends ServiceImpl<TalkMoneyActivityRecordMapper, TalkMoneyActivityRecord> implements ITalkMoneyActivityRecordService {

	@Override
	public IPage<TalkMoneyActivityRecordVO> selectTalkMoneyActivityRecordPage(IPage<TalkMoneyActivityRecordVO> page, TalkMoneyActivityRecordVO talkMoneyActivityRecord) {
		QueryWrapper<TalkMoneyActivityRecordVO> queryWrapper = getQueryWrapper(talkMoneyActivityRecord);
		return page.setRecords(baseMapper.selectTalkMoneyActivityRecordPage(page, queryWrapper));
	}

	@Override
	public IPage<TalkMoneyActivitySummaryVO> selectTalkMoneyActivitySummaryPage(IPage<TalkMoneyActivitySummaryVO> page, TalkMoneyActivitySummaryVO talkMoneyActivitySummaryVO) {
		LocalDateTime todayBegTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
		LocalDateTime monthBegTime = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0).withNano(0);
		return page.setRecords(baseMapper.selectTalkMoneyActivitySummaryPage(page, talkMoneyActivitySummaryVO.getUserId(), todayBegTime, monthBegTime));
	}

	@Override
	public ActivitySummaryTotalVO selectSummary() {
		LocalDateTime todayBegTime = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
		LocalDateTime monthBegTime = LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()).withHour(0).withMinute(0).withSecond(0).withNano(0);

		Map<String, Object> todayMap = this.getMap(Wrappers.<TalkMoneyActivityRecord>query()
			.select("IFNULL(sum(activity_award),0) as total ").lambda()
			.ge(TalkMoneyActivityRecord::getCreateTime, todayBegTime));
		BigDecimal todayMoney = new BigDecimal(todayMap.getOrDefault("total",0).toString());

		Map<String, Object> monthMap = this.getMap(Wrappers.<TalkMoneyActivityRecord>query()
			.select("IFNULL(sum(activity_award),0) as total ").lambda()
			.ge(TalkMoneyActivityRecord::getCreateTime, monthBegTime));
		BigDecimal monthMoney = new BigDecimal(monthMap.getOrDefault("total",0).toString());

		Map<String, Object> totalMap = this.getMap(Wrappers.<TalkMoneyActivityRecord>query()
			.select("IFNULL(sum(activity_award),0) as total ").lambda());
		BigDecimal totalMoney = new BigDecimal(totalMap.getOrDefault("total",0).toString());

		ActivitySummaryTotalVO summaryTotalVO = new ActivitySummaryTotalVO();
		summaryTotalVO.setTodayMoney(todayMoney);
		summaryTotalVO.setMonthMoney(monthMoney);
		summaryTotalVO.setTotalMoney(totalMoney);
		return summaryTotalVO;
	}

	public QueryWrapper<TalkMoneyActivityRecordVO> getQueryWrapper(TalkMoneyActivityRecordVO talkMoneyActivityRecordVO) {
		QueryWrapper<TalkMoneyActivityRecordVO> queryWrapper = Condition.getQueryWrapper(talkMoneyActivityRecordVO);
		if (Func.isNotBlank(talkMoneyActivityRecordVO.getStartTime())) {
			queryWrapper.ge("r.create_time", talkMoneyActivityRecordVO.getStartTime());
		}
		if (Func.isNotBlank(talkMoneyActivityRecordVO.getEndTime())) {
			queryWrapper.lt("r.create_time", talkMoneyActivityRecordVO.getEndTime());
		}
		if (talkMoneyActivityRecordVO.getUserId() != null) {
			queryWrapper.eq("u.id", talkMoneyActivityRecordVO.getUserId());
		}
		if (StringUtil.isNotBlank(talkMoneyActivityRecordVO.getNickName())) {
			queryWrapper.like("u.nickName", talkMoneyActivityRecordVO.getNickName());
		}
		if (talkMoneyActivityRecordVO.getActivityType() != null) {
			queryWrapper.eq("r.activity_type", talkMoneyActivityRecordVO.getActivityType());
		}
		return queryWrapper;
	}

	@Override
	public List<TalkMoneyActivityRecordExcelVo> exportTalkMoneyActivityRecord(Map<String, Object> talkMoneyActivityRecord) {
		return baseMapper.exportTalkMoneyActivityRecord(Condition.getQueryWrapper(talkMoneyActivityRecord, TalkMoneyActivityRecord.class));
	}

}
