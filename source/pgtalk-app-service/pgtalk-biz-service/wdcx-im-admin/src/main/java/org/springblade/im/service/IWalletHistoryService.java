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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.excel.WalletHistoryReportExcelVO;
import org.springblade.im.finance.dto.WalletHistoryReportDTO;
import org.springblade.im.finance.enums.DestTypeEnum;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.dto.WalletHistoryDTO;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.excel.WalletHistoryExcelVo;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.vo.WalletHistoryReportVO;
import org.springblade.im.live.dto.VoiceUserIncomeDTO;
import org.springblade.im.finance.vo.WalletHistoryVO;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

/**
 *  服务类
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface IWalletHistoryService extends IService<WalletHistory> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param walletHistory
	 * @return
	 */
	IPage<WalletHistoryVO> selectWalletHistoryPage(IPage<WalletHistoryVO> page, WalletHistoryDTO walletHistory);


	/**
	 * 保存钱包历史
	 * @param userId
	 * @param destId
	 * @param amount
	 * @param moneyType
	 * @param destType
	 * @param moneyDirect
	 * @param content
	 * @return
	 */
	Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, Integer moneyType, Integer destType, Integer moneyDirect, String content, String extendData);

    Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, MoneyTypeEnum moneyType, DestTypeEnum destType, IncomeAndExpenses moneyDirect, String content, String extendData, WalletAccountEnum walletAccount);

    /**
	 * 保存钱包历史
	 * @param userId
	 * @param destId
	 * @param amount
	 * @param moneyType
	 * @param destType
	 * @param moneyDirect
	 * @param content
	 * @return
	 */
	Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, MoneyTypeEnum moneyType, DestTypeEnum destType, IncomeAndExpenses moneyDirect, String content, String extendData);


	Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, Integer moneyType, Integer destType, Integer moneyDirect, String content, String extendData, Integer walletType);

	/**
	 * 導出
	 * @param walletHistory
	 * @return
	 */
    List<WalletHistoryExcelVo> exportWalletHistory(WalletHistoryDTO walletHistory);

	/**
	 * 根据类型统计
	 *
	 * @param moneyType
	 * @return
	 */
	BigDecimal sumWalletHistory(Integer moneyType);

	BigDecimal sumWalletHistory(Long userId, Integer moneyType, long startTime, long endTime);

	/**
	 * 统计收支
	 * @param moneyDirect
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	BigDecimal sumIncomeAndExpenses(Long userId, Integer moneyDirect, long startTime, long endTime);

	List<VoiceUserIncomeDTO> getListByTime(Integer moneyDirect, Integer walletType, Long begTime, Long endTime);


    BigDecimal sumConsumptionMoney(List<Long> userIds, Long startTime, Long endTime);

	List<Map<String, Object>> sumConsumptionMoney(Long startTime, Long endTime, BigDecimal limit, List<Long> userIds);

	IPage<WalletHistoryVO> getAgentWalletHistory(IPage<WalletHistoryVO> page, WalletHistoryDTO walletHistory);

	List<WalletHistoryExcelVo> agentWalletHistoryExport(WalletHistoryDTO walletHistoryDTO);

    IPage<WalletHistoryReportVO> getWalletHistoryReport (IPage<WalletHistoryReportVO> page, WalletHistoryReportDTO walletHistory) throws ParseException;

    List<WalletHistoryReportExcelVO> exportWalletHistoryReport (WalletHistoryReportDTO walletHistory) throws ParseException;
}
