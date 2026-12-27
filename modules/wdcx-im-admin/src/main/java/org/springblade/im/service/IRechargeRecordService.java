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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.finance.entity.RechargeRecord;
import org.springblade.im.excel.RechargeExcelVo;
import org.springblade.im.finance.vo.RechargeRecordVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 充值记录表 服务类
 *
 * @author BladeX
 * @since 2020-03-19
 */
public interface IRechargeRecordService extends IService<RechargeRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param rechargeRecord
	 * @return
	 */
	IPage<RechargeRecordVO> selectRechargeRecordPage(IPage<RechargeRecordVO> page, RechargeRecordVO rechargeRecord);

	/**
	 * 導出
	 * @param queryWrapper
	 * @return
	 */
    List<RechargeExcelVo> exportRechargeRecord(QueryWrapper<RechargeRecord> queryWrapper);

	/**
	 * 统计金砖充值点数
	 *
	 * @param source
	 * @return
	 */
	BigDecimal sumJzRechargeTotal(String source);

	/**
	 * 统计 jz hk 充值点数
	 * @param userId
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	BigDecimal sumRechargePgTotal(Long userId, Long startTime, Long endTime);
}
