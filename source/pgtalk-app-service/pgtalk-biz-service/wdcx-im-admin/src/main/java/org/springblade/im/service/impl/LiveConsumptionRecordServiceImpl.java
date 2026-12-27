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
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.enums.DiamondWithdrawStatus;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.im.mapper.LiveConsumptionRecordMapper;
import org.springblade.im.model.excel.LiveConsumptionRecordExcelVo;
import org.springblade.im.service.ILiveConsumptionRecordService;
import org.springblade.im.service.ILiveUserService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 直播消费记录 服务实现类
 *
 * @author BladeX
 * @since 2021-01-18
 */
@Service
@AllArgsConstructor
public class LiveConsumptionRecordServiceImpl extends ServiceImpl<LiveConsumptionRecordMapper, LiveConsumptionRecord> implements ILiveConsumptionRecordService {

	private final ILiveUserService liveUserService;

	@Override
	public IPage<LiveConsumptionRecordVO> selectLiveConsumptionRecordPage(IPage<LiveConsumptionRecordVO> page, LiveConsumptionRecordVO liveConsumptionRecord) {
		return page.setRecords(baseMapper.selectLiveConsumptionRecordPage(page, liveConsumptionRecord));
	}

	@Override
	public List<LiveConsumptionRecordExcelVo> exportLiveConsumptionRecord(Map<String, Object> liveConsumptionRecord) {
		return exportLiveConsumptionRecord(liveConsumptionRecord, new ArrayList<>());
	}

	@Override
	public List<LiveConsumptionRecordExcelVo> exportAgentLiveConsumptionRecord(Map<String, Object> liveConsumptionRecord) {
		List<Long> anchorList = liveUserService.getAgentAnchorList(AuthUtil.getUserId());
		List<LiveConsumptionRecordExcelVo> list = new LinkedList<>();
		if (anchorList.size() > 0) {
			return exportLiveConsumptionRecord(liveConsumptionRecord, anchorList);
		}
		return list;
	}

	private List<LiveConsumptionRecordExcelVo> exportLiveConsumptionRecord(Map<String, Object> liveConsumptionRecord, List<Long> anchorList) {
		List<LiveConsumptionRecordExcelVo> list = new LinkedList<>();
		List<LiveConsumptionRecord> records = this.list(
			Condition.getQueryWrapper(liveConsumptionRecord, LiveConsumptionRecord.class)
				.lambda()
				.in(!anchorList.isEmpty() && anchorList.size() > 0, LiveConsumptionRecord::getAnchorId, anchorList)
				.orderByDesc(LiveConsumptionRecord::getCreateTime));
		records.stream().forEach(item -> {
			LiveConsumptionRecordExcelVo excelVo = new LiveConsumptionRecordExcelVo();
			BeanUtil.copy(item, excelVo);
			list.add(excelVo);
		});
		return list;
	}

	@Override
	public List<Map<String, Object>> getAgentAnchorUserDiamondConsumptionList(List<Long> anchorList, String startTime, String endTime) {
		QueryWrapper<LiveConsumptionRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(total),0) as total", "anchor_id as userId");
		queryWrapper.lambda()
			.in(LiveConsumptionRecord::getAnchorId, anchorList)
			.eq(LiveConsumptionRecord::getCurrencyType, LiveCurrencyType.钻石.getCode())
			.eq(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.groupBy(LiveConsumptionRecord::getAnchorId)
		;
		return this.listMaps(queryWrapper);
	}

	@Override
	public BigDecimal countAgentAnchorUserDiamondConsumption(List<Long> anchorList, String startTime, String endTime) {
		QueryWrapper<LiveConsumptionRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(total), 0) as total");
		queryWrapper.lambda()
			.in(LiveConsumptionRecord::getAnchorId, anchorList)
			.eq(LiveConsumptionRecord::getCurrencyType, LiveCurrencyType.钻石.getCode())
			.eq(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
		;
		Map<String, Object> map = this.getMap(queryWrapper);
		if (Func.isEmpty(map)) {
			return BigDecimal.ZERO;
		}
		return new BigDecimal(Func.toStr(map.get("total"), "0"));
	}

	@Override
	public BigDecimal countAgentAnchorUserDiamondConsumption(Long anchorId, String startTime, String endTime) {
		QueryWrapper<LiveConsumptionRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(total), 0) as total");
		queryWrapper.lambda()
			.eq(LiveConsumptionRecord::getAnchorId, anchorId)
			.eq(LiveConsumptionRecord::getCurrencyType, LiveCurrencyType.钻石.getCode())
			.eq(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
		;
		Map<String, Object> map = this.getMap(queryWrapper);
		if (Func.isEmpty(map)) {
			return BigDecimal.ZERO;
		}
		return new BigDecimal(Func.toStr(map.get("total"), "0"));
	}

	@Override
	public boolean updateWithdrawStatus(List<Long> anchorList, String startTime, String endTime) {
		return this.update(Wrappers.<LiveConsumptionRecord>lambdaUpdate()
			.in(LiveConsumptionRecord::getAnchorId, anchorList)
			.eq(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.set(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

	@Override
	public boolean updateWithdrawStatus(Long anchorId, String startTime, String endTime) {
		return this.update(Wrappers.<LiveConsumptionRecord>lambdaUpdate()
			.eq(LiveConsumptionRecord::getAnchorId, anchorId)
			.eq(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.set(LiveConsumptionRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}
}
