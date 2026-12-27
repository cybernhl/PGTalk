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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.excel.WalletHistoryExcelVo;
import org.springblade.im.excel.WalletHistoryReportExcelVO;
import org.springblade.im.finance.dto.WalletHistoryDTO;
import org.springblade.im.finance.dto.WalletHistoryReportDTO;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.enums.DestTypeEnum;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.vo.WalletHistoryReportVO;
import org.springblade.im.finance.vo.WalletHistoryVO;
import org.springblade.im.live.dto.VoiceUserIncomeDTO;
import org.springblade.im.mapper.WalletHistoryMapper;
import org.springblade.im.service.IUserService;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 服务实现类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Slf4j
@Service
public class WalletHistoryServiceImpl extends ServiceImpl<WalletHistoryMapper, WalletHistory> implements IWalletHistoryService {

	@Autowired
	private IUserService userService;

	@Override
	public IPage<WalletHistoryVO> selectWalletHistoryPage(IPage<WalletHistoryVO> page, WalletHistoryDTO walletHistory) {
		QueryWrapper<WalletHistoryVO> queryWrapper = getWalletHistoryQw(walletHistory);
		if (checkObjAllFieldsIsNull(walletHistory)) {
			Page<WalletHistory> walletHistoryPage = new Page<>(page.getCurrent(), page.getSize());
			walletHistoryPage.setSearchCount(false);
			int count = this.count(Wrappers.<WalletHistory>lambdaQuery().eq(WalletHistory::getWalletType, walletHistory.getWalletType()));
			page.setTotal(count);
			return page.setRecords(baseMapper.selectWalletHistoryPage(walletHistoryPage, queryWrapper));
		}
		return page.setRecords(baseMapper.selectWalletHistoryPage(page, queryWrapper));
	}

	/**
	 * 判断对象中属性值是否全为空
	 *
	 * @param object
	 * @return
	 */
	private boolean checkObjAllFieldsIsNull(Object object) {
		if (null == object) {
			return true;
		}
		try {
			for (Field f : object.getClass().getDeclaredFields()) {
				f.setAccessible(true);
				String name = f.getName();
				if (Func.equals(name, "serialVersionUID") || Func.equals(name, "walletType")) {
					continue;
				}
				if (f.get(object) != null && Func.isNotBlank(f.get(object).toString())) {
					return false;
				}
			}
			for (Field f : object.getClass().getSuperclass().getDeclaredFields()) {
				f.setAccessible(true);
				String name = f.getName();
				if (Func.equals(name, "serialVersionUID") || Func.equals(name, "walletType")) {
					continue;
				}
				if (f.get(object) != null && Func.isNotBlank(f.get(object).toString())) {
					return false;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}

	@Override
	public Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, MoneyTypeEnum moneyType, DestTypeEnum destType, IncomeAndExpenses moneyDirect, String content, String extendData, WalletAccountEnum walletAccount) {
		return saveWalletHistory(userId, destId, amount, moneyType.getCode(), destType.getCode(), moneyDirect.getCode(), content, extendData, walletAccount.getCode());
	}

	@Override
	public Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, MoneyTypeEnum moneyType, DestTypeEnum destType, IncomeAndExpenses moneyDirect, String content, String extendData) {
		return saveWalletHistory(userId, destId, amount, moneyType.getCode(), destType.getCode(), moneyDirect.getCode(), content, extendData);
	}

	@Override
	public Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, Integer moneyType, Integer destType, Integer moneyDirect, String content, String extendData) {
		return saveWalletHistory(userId, destId, amount, moneyType, destType, moneyDirect, content, extendData, WalletAccountEnum.普通账户.getCode());
	}

	@Override
	public Long saveWalletHistory(Long userId, Long destId, BigDecimal amount, Integer moneyType, Integer destType, Integer moneyDirect, String content, String extendData, Integer walletType) {
		WalletHistory history = new WalletHistory();
		history.setAmount(amount);
		history.setDestId(destId);
		history.setUserId(userId);
		history.setMoneyDirect(moneyDirect);
		history.setDestType(destType);
		history.setMoneyType(moneyType);
		history.setContent(content);
		history.setRemark(content);
		history.setExtendData(extendData);
		history.setWalletType(walletType);
		history.setOccurTime(System.currentTimeMillis());
		save(history);
		return history.getId();
	}

	@Override
	public List<WalletHistoryExcelVo> exportWalletHistory(WalletHistoryDTO walletHistoryDTO) {
		QueryWrapper<WalletHistoryVO> queryWrapper = getWalletHistoryQw(walletHistoryDTO);
		List<WalletHistoryExcelVo> walletHistoryList = baseMapper.exportWalletHistory(queryWrapper);
		walletHistoryList.forEach(walletHistory -> {
			if (Func.equals("2", walletHistory.getDestType()) && Func.equals("4", walletHistory.getMoneyType())) {
				String content = "(" + walletHistory.getContent() + ")";
				walletHistory.setDestType(DestTypeEnum.getEnumByCode(Func.toInt(walletHistory.getDestType())).getValue().concat(content));
			} else {
				walletHistory.setDestType(DestTypeEnum.getEnumByCode(Func.toInt(walletHistory.getDestType())).getValue());
			}
			walletHistory.setMoneyType(MoneyTypeEnum.getEnumByCode(Func.toInt(walletHistory.getMoneyType())).getValue());
			String moneyDirect = walletHistory.getMoneyDirect();
			String property = "支出";
			if (moneyDirect.equals("1")) {
				property = "收入";
			}
			walletHistory.setMoneyDirect(property);
		});
		return walletHistoryList;
	}

	/**
	 * 查詢構造
	 *
	 * @author Tyd
	 * @date 2020/5/13 16:33
	 */
	private QueryWrapper<WalletHistoryVO> getWalletHistoryQw(WalletHistoryDTO walletHistory) {

		QueryWrapper<WalletHistoryVO> queryWrapper = new QueryWrapper<>();

		queryWrapper
			.like(Func.isNotBlank(walletHistory.getNickName()), "nickName", walletHistory.getNickName())
			.ge(Func.isNotEmpty(walletHistory.getStartTime()) && Func.isNotEmpty(walletHistory.getEndTime()), "wh.occurTime", walletHistory.getStartTime())
			.le(Func.isNotEmpty(walletHistory.getStartTime()) && Func.isNotEmpty(walletHistory.getEndTime()), "wh.occurTime", walletHistory.getEndTime())
			.eq(Func.isNotEmpty(walletHistory.getDestId()), "wh.destId", walletHistory.getDestId())
			.eq(Func.isNotEmpty(walletHistory.getMoneyDirect()), "wh.moneyDirect", walletHistory.getMoneyDirect())
			.eq(Func.isNotEmpty(walletHistory.getMoneyType()), "wh.moneyType", walletHistory.getMoneyType())
			.eq(Func.isNotEmpty(walletHistory.getDestType()), "wh.destType", walletHistory.getDestType())
			.eq(Func.isNotEmpty(walletHistory.getUserId()), "wh.userId", walletHistory.getUserId())
			.eq(Func.isNotEmpty(walletHistory.getId()), "wh.id", walletHistory.getId())
			.eq(Func.isNotEmpty(walletHistory.getWalletType()), "wh.wallet_type", walletHistory.getWalletType())
			.orderByDesc("wh.occurTime")
		;

		return queryWrapper;
	}

	@Override
	public BigDecimal sumWalletHistory(Integer moneyType) {
		Map<String, Object> map = this.getMap(Wrappers.<WalletHistory>query().select("IFNULL(sum(amount),0) as total").lambda().eq(WalletHistory::getMoneyType, moneyType));
		return new BigDecimal(map.get("total").toString());
	}

	@Override
	public BigDecimal sumWalletHistory(Long userId, Integer moneyType, long startTime, long endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<WalletHistory>query()
			.select("IFNULL(sum(amount),0) as total")
			.lambda().eq(WalletHistory::getMoneyType, moneyType)
			.eq(WalletHistory::getUserId, userId)
			.eq(WalletHistory::getMoneyType, moneyType)
			.between(startTime > 0 && endTime > 0, WalletHistory::getOccurTime, startTime, endTime)
		);
		return new BigDecimal(map.get("total").toString());
	}


	@Override
	public BigDecimal sumIncomeAndExpenses(Long userId, Integer moneyDirect, long startTime, long endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<WalletHistory>query()
			.select("IFNULL(sum(amount),0) as total").lambda()
			.eq(WalletHistory::getUserId, userId)
			.eq(WalletHistory::getMoneyDirect, moneyDirect)
			.between(startTime > 0 && endTime > 0, WalletHistory::getOccurTime, startTime, endTime)
		);
		return new BigDecimal(map.get("total").toString());
	}

	@Override
	public List<VoiceUserIncomeDTO> getListByTime(Integer moneyDirect, Integer walletType, Long begTime, Long endTime) {
		return baseMapper.selectListByTime(moneyDirect, walletType, begTime, endTime);
	}

	@Override
	public BigDecimal sumConsumptionMoney(List<Long> userIds, Long startTime, Long endTime) {
		return baseMapper.sumConsumptionMoneyTotal(userIds, startTime, endTime);
	}

	@Override
	public List<Map<String, Object>> sumConsumptionMoney(Long startTime, Long endTime, BigDecimal limit, List<Long> userIds) {
		return baseMapper.sumConsumptionMoney(startTime, endTime, limit, userIds);
	}

	@Override
	public IPage<WalletHistoryVO> getAgentWalletHistory(IPage<WalletHistoryVO> page, WalletHistoryDTO walletHistory) {
		QueryWrapper<WalletHistoryVO> queryWrapper = getAgentWalletHistoryQw(walletHistory);
		return page.setRecords(baseMapper.selectAgentWalletHistoryPage(page, queryWrapper));
	}

	@Override
	public List<WalletHistoryExcelVo> agentWalletHistoryExport(WalletHistoryDTO walletHistoryDTO) {
		QueryWrapper<WalletHistoryVO> queryWrapper = getAgentWalletHistoryQw(walletHistoryDTO);
		List<WalletHistoryExcelVo> walletHistoryList = baseMapper.selectAgentWalletHistoryList(queryWrapper);
		walletHistoryList.forEach(walletHistory -> {
			if (Func.equals("2", walletHistory.getDestType()) && Func.equals("4", walletHistory.getMoneyType())) {
				String content = "(" + walletHistory.getContent() + ")";
				walletHistory.setDestType(DestTypeEnum.getEnumByCode(Func.toInt(walletHistory.getDestType())).getValue().concat(content));
			} else {
				walletHistory.setDestType(DestTypeEnum.getEnumByCode(Func.toInt(walletHistory.getDestType())).getValue());
			}
			walletHistory.setMoneyType(MoneyTypeEnum.getEnumByCode(Func.toInt(walletHistory.getMoneyType())).getValue());
			String moneyDirect = walletHistory.getMoneyDirect();
			String property = "支出";
			if (moneyDirect.equals("1")) {
				property = "收入";
			}
			walletHistory.setMoneyDirect(property);
		});
		return walletHistoryList;
	}

	@Override
	public IPage<WalletHistoryReportVO> getWalletHistoryReport(IPage<WalletHistoryReportVO> page, WalletHistoryReportDTO walletHistory) throws ParseException {

		List<Integer> moneyTypeList = moneyTypeList();
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		Long registerStartTime = null;
		if(StringUtil.isNotBlank(walletHistory.getRegisterStartTime())) {
			registerStartTime = simpleDateFormat.parse(walletHistory.getRegisterStartTime()).getTime();
		}

		Long registerEndTime = null;
		if (StringUtil.isNotBlank(walletHistory.getRegisterEndTime())) {
			registerEndTime = simpleDateFormat.parse(walletHistory.getRegisterEndTime()).getTime();
		}
		Long startTime = null;
		Long endTime = null;
		if (StringUtil.isNotBlank(walletHistory.getStartTime())) {
			startTime = simpleDateFormat.parse(walletHistory.getStartTime()).getTime();
		}
		if (StringUtil.isNotBlank(walletHistory.getEndTime())) {
			endTime = simpleDateFormat.parse(walletHistory.getEndTime()).getTime();
		}
		List<Long> excludeRecommendUserIds = new ArrayList<>();
		if (StringUtil.isNotBlank(walletHistory.getExcludeRecommendUserIds())) {
			String[] list = walletHistory.getExcludeRecommendUserIds().split(",");
			for (String s : list) {
				excludeRecommendUserIds.add(Long.parseLong(s));
			}
		}

		List<WalletHistoryReportVO> walletHistoryReportVOList = baseMapper.selectWalletHistoryReport(
			page,
			startTime,
			endTime,
			registerStartTime,
			registerEndTime,
			walletHistory.getMinRechargeAmount(),
			walletHistory.getMinConsumerAmount(),
			excludeRecommendUserIds,
			moneyTypeList);
		log.info("walletHistoryReportVOList: {}", walletHistoryReportVOList);
		for (WalletHistoryReportVO walletHistoryReportVO : walletHistoryReportVOList) {
			walletHistoryReportVO
				.setRegisterTime(DateUtil.formatDateTime(new Date(Long.parseLong(walletHistoryReportVO.getRegisterTime()))));
		}
		return page.setRecords(walletHistoryReportVOList);
	}

	@Override
	public List<WalletHistoryReportExcelVO> exportWalletHistoryReport(WalletHistoryReportDTO walletHistory) throws ParseException {
		List<Integer> moneyTypeList = moneyTypeList();
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		Long registerStartTime = null;
		if(StringUtil.isNotBlank(walletHistory.getRegisterStartTime())) {
			registerStartTime = simpleDateFormat.parse(walletHistory.getRegisterStartTime()).getTime();
		}

		Long registerEndTime = null;
		if (StringUtil.isNotBlank(walletHistory.getRegisterEndTime())) {
			registerEndTime = simpleDateFormat.parse(walletHistory.getRegisterEndTime()).getTime();
		}
		Long startTime = null;
		Long endTime = null;
		if (StringUtil.isNotBlank(walletHistory.getStartTime())) {
			startTime = simpleDateFormat.parse(walletHistory.getStartTime()).getTime();
		}
		if (StringUtil.isNotBlank(walletHistory.getEndTime())) {
			endTime = simpleDateFormat.parse(walletHistory.getEndTime()).getTime();
		}
		List<Long> excludeRecommendUserIds = new ArrayList<>();
		if (StringUtil.isNotBlank(walletHistory.getExcludeRecommendUserIds())) {
			String[] list = walletHistory.getExcludeRecommendUserIds().split(",");
			for (String s : list) {
				excludeRecommendUserIds.add(Long.parseLong(s));
			}
		}

		List<WalletHistoryReportExcelVO> walletHistoryReportVOList = baseMapper.exportWalletHistoryReport(
			startTime,
			endTime,
			registerStartTime,
			registerEndTime,
			walletHistory.getMinRechargeAmount(),
			walletHistory.getMinConsumerAmount(),
			excludeRecommendUserIds,
			moneyTypeList);
		log.info("walletHistoryReportVOList: {}", walletHistoryReportVOList);
		for (WalletHistoryReportExcelVO walletHistoryReportVO : walletHistoryReportVOList) {
			walletHistoryReportVO
				.setRegisterTime(DateUtil.formatDateTime(new Date(Long.parseLong(walletHistoryReportVO.getRegisterTime()))));
		}
		return walletHistoryReportVOList;
	}

	private Map<Long, ImUser> userListToMap(List<ImUser> userList) {
		Map<Long, ImUser> userMap = new HashMap<>();
		for (ImUser record : userList) {
			userMap.put(record.getId(), record);
		}
		return userMap;
	}

	private List<Integer> moneyTypeList() {
		MoneyTypeEnum[] moneyTypeEnums = {

			// 储值
			MoneyTypeEnum.信用卡充值,
			MoneyTypeEnum.CZ,
			MoneyTypeEnum.LinePay充值,

			// 消费
			MoneyTypeEnum.PG支付出款,
			MoneyTypeEnum.直播礼物打赏,
			MoneyTypeEnum.游戏充值支付,
			MoneyTypeEnum.付费房间,
			MoneyTypeEnum.理髮充值支付,
			MoneyTypeEnum.PGP兌換鑽石支出,
			MoneyTypeEnum.外送服務費,
			MoneyTypeEnum.外送服務優先費
		};
		return Arrays.stream(moneyTypeEnums).map(MoneyTypeEnum::getCode).collect(Collectors.toList());
	}

	/**
	 * 查詢構造
	 *
	 * @author Tyd
	 * @date 2020/5/13 16:33
	 */
	private QueryWrapper<WalletHistoryVO> getAgentWalletHistoryQw(WalletHistoryDTO walletHistory) {
		Long agentId = AuthUtil.getUserId();
		return new QueryWrapper<WalletHistoryVO>()
			.eq("wh.wallet_type", WalletAccountEnum.商家账户.getCode())
			.ge(Func.isNotEmpty(walletHistory.getStartTime()) && Func.isNotEmpty(walletHistory.getEndTime()), "wh.occurTime", walletHistory.getStartTime())
			.le(Func.isNotEmpty(walletHistory.getStartTime()) && Func.isNotEmpty(walletHistory.getEndTime()), "wh.occurTime", walletHistory.getEndTime())
			.eq(Func.isNotEmpty(walletHistory.getId()), "wh.id", walletHistory.getId())
			.eq(Func.isNotEmpty(walletHistory.getUserId()), "wh.userId", walletHistory.getUserId())
			.eq(Func.isNotEmpty(walletHistory.getDestId()), "wh.destId", walletHistory.getDestId())
			.like(Func.isNotBlank(walletHistory.getNickName()), "u.nickName", walletHistory.getNickName())
			.eq(Func.isNotEmpty(walletHistory.getMoneyDirect()), "wh.moneyDirect", walletHistory.getMoneyDirect())
			.eq(Func.isNotEmpty(walletHistory.getMoneyType()), "wh.moneyType", walletHistory.getMoneyType())
			.eq(Func.isNotEmpty(walletHistory.getDestType()), "wh.destType", walletHistory.getDestType())
			.eq(Func.isNotEmpty(agentId), "b.agent_id", agentId)
			.orderByDesc("wh.occurTime")
			;
	}
}
