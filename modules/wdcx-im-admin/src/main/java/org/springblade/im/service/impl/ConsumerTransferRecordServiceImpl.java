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
import org.springblade.im.excel.ConsumerTransferReportExcelVO;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;
import org.springblade.im.finance.vo.ConsumerTransferReportVO;
import org.springblade.im.live.enums.DiamondWithdrawStatus;
import org.springblade.im.mapper.ConsumerTransferRecordMapper;
import org.springblade.im.service.IConsumerTransferRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 消费转账记录 服务实现类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Service
public class ConsumerTransferRecordServiceImpl extends ServiceImpl<ConsumerTransferRecordMapper, ConsumerTransferRecord> implements IConsumerTransferRecordService {

	@Override
	public IPage<ConsumerTransferRecordVO> selectConsumerTransferRecordPage(IPage<ConsumerTransferRecordVO> page, ConsumerTransferRecordVO consumerTransferRecord) {
		return page.setRecords(baseMapper.selectConsumerTransferRecordPage(page, consumerTransferRecord));
	}

	@Override
	public IPage<ConsumerTransferReportVO> selectConsumerTransferReportPage(IPage<ConsumerTransferReportVO> page, ConsumerTransferReportVO consumerTransferReport) {
		QueryWrapper<ConsumerTransferReportVO> queryWrapper = getQueryWrapper(consumerTransferReport);
		return page.setRecords(baseMapper.selectConsumerTransferReportPage(page, queryWrapper));
	}

	@Override
	public List<ConsumerTransferReportExcelVO> exportConsumerTransferReport(ConsumerTransferReportVO consumerTransferReport) {
		QueryWrapper<ConsumerTransferReportVO> queryWrapper = getQueryWrapper(consumerTransferReport);
		return baseMapper.exportConsumerTransferReport(queryWrapper);
	}

	@Override
	public BigDecimal countAgentBusinessUserConsumption(List<Long> businessList, String startTime, String endTime) {
		QueryWrapper<ConsumerTransferRecord> queryWrapper = getAgentQueryWrapper(businessList, startTime, endTime);
		return baseMapper.selectCountAgentBusinessUserConsumption(queryWrapper);
	}

	private QueryWrapper<ConsumerTransferReportVO> getQueryWrapper(ConsumerTransferReportVO consumerTransferReport) {
		QueryWrapper<ConsumerTransferReportVO> queryWrapper = Condition.getQueryWrapper(consumerTransferReport);
		queryWrapper.eq("r.order_status", 0);
		queryWrapper.eq("b.status",1);
		if (Func.isNotBlank(consumerTransferReport.getBegTime())) {
			queryWrapper.ge("r.create_time", consumerTransferReport.getBegTime());
		}
		if (Func.isNotBlank(consumerTransferReport.getEndTime())) {
			queryWrapper.lt("r.create_time", consumerTransferReport.getEndTime());
		}
		if (consumerTransferReport.getUserId() != null) {
			queryWrapper.eq("b.user_id", consumerTransferReport.getUserId());
		}
		if (consumerTransferReport.getId() != null) {
			queryWrapper.eq("b.id", consumerTransferReport.getId());
		}
		if (StringUtil.isNotBlank(consumerTransferReport.getDistrict())) {
			queryWrapper.like("b.district", consumerTransferReport.getDistrict());
		}
		if (StringUtil.isNotBlank(consumerTransferReport.getProvince())) {
			queryWrapper.eq("b.province", consumerTransferReport.getProvince());
		}
		if (StringUtil.isNotBlank(consumerTransferReport.getCity())) {
			queryWrapper.eq("b.city", consumerTransferReport.getCity());
		}
		queryWrapper.groupBy("b.user_id");
		return queryWrapper;
	}

	private QueryWrapper<ConsumerTransferRecord> getAgentQueryWrapper(List<Long> businessList, String startTime, String endTime) {
		QueryWrapper<ConsumerTransferRecord> queryWrapper = Condition.getQueryWrapper(new ConsumerTransferRecord());
		return queryWrapper
			.eq("r.order_type", 1)
			.eq("r.withdraw_status", 0)
			.eq("r.order_status", 0)
			.in("r.dest_id", businessList)
			.ge("r.create_time", startTime)
			.lt("r.create_time", endTime);
	}

	@Override
	public boolean updateWithdrawStatus(List<Long> businessList, String startTime, String endTime) {
		return this.update(Wrappers.<ConsumerTransferRecord>lambdaUpdate()
			.in(ConsumerTransferRecord::getDestId, businessList)
			.eq(ConsumerTransferRecord::getOrderType, 1)
			.eq(ConsumerTransferRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.set(ConsumerTransferRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

	@Override
	public boolean updateWithdrawStatus(Long business) {
		return this.update(Wrappers.<ConsumerTransferRecord>lambdaUpdate()
			.eq(ConsumerTransferRecord::getDestId, business)
			.eq(ConsumerTransferRecord::getOrderType, 1)
			.eq(ConsumerTransferRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.set(ConsumerTransferRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

	@Override
	public List<Map<String, Object>> getAgentBusinessUserConsumptionList(List<Long> businessList, String startTime, String endTime) {
		QueryWrapper<ConsumerTransferRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(merchant_real_money),0) as total", "dest_id as userId");
		queryWrapper.lambda()
			.in(ConsumerTransferRecord::getDestId, businessList)
			.eq(ConsumerTransferRecord::getOrderStatus,0)
			.eq(ConsumerTransferRecord::getOrderType, 1)
			.eq(ConsumerTransferRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.groupBy(ConsumerTransferRecord::getDestId)
		;
		return this.listMaps(queryWrapper);
	}

}
