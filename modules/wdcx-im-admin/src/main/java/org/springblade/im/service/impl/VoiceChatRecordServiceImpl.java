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
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.live.dto.VoiceChatRecordSearchDTO;
import org.springblade.im.live.dto.VoiceUserIncomeDTO;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.DiamondWithdrawStatus;
import org.springblade.im.live.enums.VoiceChatType;
import org.springblade.im.live.vo.VoiceChatRecordVO;
import org.springblade.im.mapper.VoiceChatRecordMapper;
import org.springblade.im.model.excel.VoiceChatRecordExcelVo;
import org.springblade.im.service.IVoiceChatRecordService;
import org.springblade.im.service.IVoiceChatUserService;
import org.springblade.im.service.IWalletHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 声聊记录 服务实现类
 *
 * @author BladeX
 * @since 2021-03-23
 */
@Slf4j
@Service
public class VoiceChatRecordServiceImpl extends ServiceImpl<VoiceChatRecordMapper, VoiceChatRecord> implements IVoiceChatRecordService {

	@Autowired
	private IWalletHistoryService walletHistoryService;
	@Autowired
	private IVoiceChatUserService voiceChatUserService;

	@Override
	public IPage<VoiceChatRecordVO> selectVoiceChatRecordPage(IPage<VoiceChatRecordVO> page, VoiceChatRecordSearchDTO voiceChatRecord) {
		QueryWrapper<VoiceChatRecordSearchDTO> queryWrapper = getQueryWrapper(voiceChatRecord);
		return page.setRecords(baseMapper.selectVoiceChatRecordPage(page, queryWrapper));
	}

	@Override
	public QueryWrapper<VoiceChatRecordSearchDTO> getQueryWrapper(VoiceChatRecordSearchDTO voiceChatRecord) {
		QueryWrapper<VoiceChatRecordSearchDTO> queryWrapper = Condition.getQueryWrapper(voiceChatRecord);
		queryWrapper.eq("order_status", 2);
		if (Func.isNotBlank(voiceChatRecord.getStartTime())) {
			queryWrapper.ge("r.create_time", voiceChatRecord.getStartTime());
		}
		if (Func.isNotBlank(voiceChatRecord.getEndTime())) {
			queryWrapper.lt("r.create_time", voiceChatRecord.getEndTime());
		}
		if (voiceChatRecord.getVoiceUserId() != null) {
			queryWrapper.eq("u1.id", voiceChatRecord.getVoiceUserId());
		}
		if (voiceChatRecord.getUserId() != null) {
			queryWrapper.eq("u2.id", voiceChatRecord.getUserId());
		}
		if (StringUtil.isNotBlank(voiceChatRecord.getVoiceNickName())) {
			queryWrapper.like("u1.nickName", voiceChatRecord.getVoiceNickName());
		}
		if (StringUtil.isNotBlank(voiceChatRecord.getNickName())) {
			queryWrapper.like("u2.nickName", voiceChatRecord.getNickName());
		}
		if (voiceChatRecord.getChatType() != null) {
			queryWrapper.eq("chat_type", voiceChatRecord.getChatType());
		}
		if (Func.isNotEmpty(voiceChatRecord.getAnchorIds()) && voiceChatRecord.getAnchorIds().size() > 0) {
			queryWrapper.in("voice_user_id", voiceChatRecord.getAnchorIds());
		}
		if (voiceChatRecord.getCurrencyType() != null) {
			queryWrapper.eq("currencyType", voiceChatRecord.getCurrencyType());
		}
		return queryWrapper;
	}

	/**
	 * 统计主播昨日收入
	 */
	@Transactional
	@Override
	public void updateYesterdayIncome() {
		Integer moneyDirect = 1;
		Long begTime = DateUtils.getBeforeDayZeroTime(1).getTime();
		Long endTime = DateUtils.getBeforeDayZeroTime(0).getTime();
		List<VoiceUserIncomeDTO> listByTime = walletHistoryService.getListByTime(moneyDirect, WalletAccountEnum.声聊账户.getCode(), begTime, endTime);

		Map<Long, BigDecimal> incomeMap = listByTime.stream().collect(Collectors.toMap(VoiceUserIncomeDTO::getUserId, VoiceUserIncomeDTO::getYesterdayIncome));

		Set<Long> userSet = incomeMap.keySet();
		List<VoiceChatUser> newList = new ArrayList<>();

		VoiceChatUser entity = new VoiceChatUser();
		entity.setYesterdayIncome(BigDecimal.ZERO);
		// 清空所有的收入
		voiceChatUserService.update(entity, new QueryWrapper<VoiceChatUser>().gt("yesterday_income", BigDecimal.ZERO));

		if (userSet.size() > 0) {
			List<VoiceChatUser> list = voiceChatUserService.list(new QueryWrapper<>(new VoiceChatUser()).in("user_id", userSet));
			for (VoiceChatUser voiceChatUser : list) {
				BigDecimal income = incomeMap.getOrDefault(voiceChatUser.getUserId(), BigDecimal.ZERO);
				if (income.compareTo(voiceChatUser.getYesterdayIncome()) == 0) {
					continue;
				}
				newList.add(new VoiceChatUser().setId(voiceChatUser.getId()).setYesterdayIncome(income).setUpdateTime(voiceChatUser.getUpdateTime()));
			}
			voiceChatUserService.updateBatchById(newList);
		}

	}

	@Override
	public IPage<VoiceChatRecordVO> getAgentVoiceChatRecord(IPage<VoiceChatRecordVO> page, VoiceChatRecordSearchDTO voiceChatRecord) {
		List<Long> anchorList = voiceChatUserService.getAgentAnchorList(AuthUtil.getUserId());
		if (anchorList.size() == 0) {
			return page;
		}
		voiceChatRecord.setAnchorIds(anchorList);
		return selectVoiceChatRecordPage(page, voiceChatRecord);
	}

	@Override
	public List<VoiceChatRecordExcelVo> exportVoiceChatAgentRecord(VoiceChatRecordSearchDTO voiceChatRecord) {
		List<Long> anchorList = voiceChatUserService.getAgentAnchorList(AuthUtil.getUserId());
		if (anchorList.size() > 0) {
			List<VoiceChatRecordVO> voiceChatRecordVOS = baseMapper.selectVoiceChatRecordPage(getQueryWrapper(voiceChatRecord));
			return wrapList(voiceChatRecordVOS);
		}
		return new ArrayList<>();
	}

	@Override
	public List<VoiceChatRecordExcelVo> exportVoiceChatRecord(VoiceChatRecordSearchDTO voiceChatRecord) {
		List<VoiceChatRecordVO> voiceChatRecordVOS = baseMapper.selectVoiceChatRecordPage(getQueryWrapper(voiceChatRecord));
		return wrapList(voiceChatRecordVOS);
	}

	@Override
	public List<Map<String, Object>> getAgentVoiceChatUserConsumptionList(List<Long> anchorList, String startTime, String endTime) {
		QueryWrapper<VoiceChatRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(consumption_money),0) as total", "voice_user_id as userId");
		queryWrapper.lambda()
			.in(VoiceChatRecord::getVoiceUserId, anchorList)
			.eq(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.groupBy(VoiceChatRecord::getVoiceUserId)
		;
		return this.listMaps(queryWrapper);
	}

	@Override
	public BigDecimal countAgentVoiceChatUserConsumption(List<Long> anchorList, String startTime, String endTime) {
		QueryWrapper<VoiceChatRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(consumption_money), 0) as total");
		queryWrapper.lambda()
			.in(VoiceChatRecord::getVoiceUserId, anchorList)
			.eq(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
		;
		Map<String, Object> map = this.getMap(queryWrapper);
		return new BigDecimal(Func.toStr(map.get("total"), "0"));
	}

	@Override
	public BigDecimal countAgentVoiceChatUserConsumption(Long anchorId, String startTime, String endTime) {
		QueryWrapper<VoiceChatRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(consumption_money), 0) as total");
		queryWrapper.lambda()
			.eq(VoiceChatRecord::getVoiceUserId, anchorId)
			.eq(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
		;
		Map<String, Object> map = this.getMap(queryWrapper);
		return new BigDecimal(Func.toStr(map.get("total"), "0"));
	}

	@Override
	public boolean updateWithdrawStatus(List<Long> anchorList, String startTime, String endTime) {
		return this.update(Wrappers.<VoiceChatRecord>lambdaUpdate()
			.in(VoiceChatRecord::getVoiceUserId, anchorList)
			.eq(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.set(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

	@Override
	public boolean updateWithdrawStatus(Long anchorId, String startTime, String endTime) {
		return this.update(Wrappers.<VoiceChatRecord>lambdaUpdate()
			.eq(VoiceChatRecord::getVoiceUserId, anchorId)
			.eq(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.set(VoiceChatRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

	private List<VoiceChatRecordExcelVo> wrapList(List<VoiceChatRecordVO> voiceChatRecordVOS) {
		List<VoiceChatRecordExcelVo> list = new LinkedList<>();
		voiceChatRecordVOS.forEach(item -> {
			VoiceChatRecordExcelVo voiceChatRecordExcelVo = new VoiceChatRecordExcelVo();
			BeanUtil.copy(item, voiceChatRecordExcelVo);
			VoiceChatType chatType = VoiceChatType.getByCode(item.getChatType());
			voiceChatRecordExcelVo.setChatType(chatType.name);

			if (chatType == VoiceChatType.TEXT) {
				voiceChatRecordExcelVo.setDetail("-/-/1");
			}
			if (Func.isEmpty(item.getStartTime()) || Func.isEmpty(item.getEndTime())) {
				voiceChatRecordExcelVo.setDetail("-/-/-");
			} else {
				if (chatType == VoiceChatType.AUDIO) {
					String time = DateUtils.getTime(item.getStartTime(), item.getEndTime());
					voiceChatRecordExcelVo.setDetail(time + "/-/-");
				}
				if (chatType == VoiceChatType.VIDEO) {
					String time = DateUtils.getTime(item.getStartTime(), item.getEndTime());
					voiceChatRecordExcelVo.setDetail("-/" + time + "/-");
				}
			}
			list.add(voiceChatRecordExcelVo);
		});
		return list;
	}
}
