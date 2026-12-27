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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.excel.WalletHistoryReportExcelVO;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.excel.WalletHistoryExcelVo;
import org.springblade.im.finance.vo.WalletHistoryReportVO;
import org.springblade.im.live.dto.VoiceUserIncomeDTO;
import org.springblade.im.finance.vo.WalletHistoryVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mapper 接口
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface WalletHistoryMapper extends BaseMapper<WalletHistory> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<WalletHistoryVO> selectWalletHistoryPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<WalletHistoryVO> wrapper);


	/**
	 * 導出
	 *
	 * @param wrapper
	 * @return
	 */
	List<WalletHistoryExcelVo> exportWalletHistory(@Param(Constants.WRAPPER) Wrapper<WalletHistoryVO> wrapper);

	List<VoiceUserIncomeDTO> selectListByTime(
		@Param("moneyDirect") Integer moneyDirect, @Param("walletType") Integer walletType,
		@Param("begTime") Long begTime, @Param("endTime") Long endTime);


	List<Map<String, Object>> sumConsumptionMoney(@Param("startTime") Long startTime, @Param("endTime") Long endTime, @Param("limit") BigDecimal limit, @Param("userIds") List<Long> userIds);

	BigDecimal sumConsumptionMoneyTotal(@Param("userIds") List<Long> userIds, @Param("startTime") Long startTime, @Param("endTime") Long endTime);

	/**
	 * 商家代理商收款记录
	 */
	List<WalletHistoryVO> selectAgentWalletHistoryPage(@Param("page") IPage<?> page, @Param(Constants.WRAPPER) Wrapper<WalletHistoryVO> wrapper);

	List<WalletHistoryExcelVo> selectAgentWalletHistoryList(@Param(Constants.WRAPPER) Wrapper<WalletHistoryVO> wrapper);

	List<WalletHistoryReportVO> selectWalletHistoryReport(
		@Param("page") IPage<?> page,
		@Param("startTime") Long startTime,
		@Param("endTime") Long endTime,
		@Param("registerStartTime") Long registerStartTime,
		@Param("registerEndTime") Long registerEndTime,
		@Param("minRechargeAmount") BigDecimal minRechargeAmount,
		@Param("minConsumerAmount") BigDecimal minConsumerAmount,
		@Param("excludeUserIdList") List<Long> excludeUserIdList,
		@Param("moneyTypeList") List<Integer> moneyTypeList

	);

	List<WalletHistoryReportExcelVO> exportWalletHistoryReport(
		@Param("startTime") Long startTime,
		@Param("endTime") Long endTime,
		@Param("registerStartTime") Long registerStartTime,
		@Param("registerEndTime") Long registerEndTime,
		@Param("minRechargeAmount") BigDecimal minRechargeAmount,
		@Param("minConsumerAmount") BigDecimal minConsumerAmount,
		@Param("excludeUserIdList") List<Long> excludeUserIdList,
		@Param("moneyTypeList") List<Integer> moneyTypeList

	);
}
