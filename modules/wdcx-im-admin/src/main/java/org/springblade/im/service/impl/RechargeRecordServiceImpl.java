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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.excel.RechargeExcelVo;
import org.springblade.im.mapper.RechargeRecordMapper;
import org.springblade.im.service.IRechargeRecordService;
import org.springblade.im.finance.vo.RechargeRecordVO;
import org.springblade.system.cache.DictCache;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 充值记录表 服务实现类
 *
 * @author BladeX
 * @since 2020-03-19
 */
@Service
public class RechargeRecordServiceImpl extends ServiceImpl<RechargeRecordMapper, RechargeRecord> implements IRechargeRecordService {

	@Override
	public IPage<RechargeRecordVO> selectRechargeRecordPage(IPage<RechargeRecordVO> page, RechargeRecordVO rechargeRecord) {
		return page.setRecords(baseMapper.selectRechargeRecordPage(page, rechargeRecord));
	}

	@Override
	public List<RechargeExcelVo> exportRechargeRecord(QueryWrapper<RechargeRecord> queryWrapper) {
		List<RechargeExcelVo> rechargeExcelVoList = baseMapper.exportRechargeRecord(queryWrapper);
		rechargeExcelVoList.forEach(recharge -> {
			recharge.setStatus("成功");
			recharge.setSource(DictCache.getValue("recharge_type", recharge.getSource()));
		});
		return rechargeExcelVoList;
	}

	@Override
	public BigDecimal sumJzRechargeTotal(String source) {
		Map<String, Object> map = this.getMap(Wrappers.<RechargeRecord>query().select("IFNULL(sum(amount),0) as total ").lambda().eq(RechargeRecord::getSource, source));
		return new BigDecimal(map.get("total").toString());
	}

	/**
	 * 統計充值總數 jz hk
	 * @param userId
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@Override
	public BigDecimal sumRechargePgTotal(Long userId, Long startTime, Long endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<RechargeRecord>query().select("IFNULL(sum(amount),0) as total ")
			.lambda().eq(Func.isNotEmpty(userId), RechargeRecord::getUserId, userId)
			.between(startTime > 0 && endTime >0, RechargeRecord::getCreateTime, startTime, endTime)
			.and(item -> item.eq(RechargeRecord::getSource, "jz").or().eq(RechargeRecord::getSource, "hk"))
		);
		String total = map.get("total").toString();
		if (Func.isBlank(total)) {
			return BigDecimal.ZERO;
		}
		return new BigDecimal(total);
	}
}
