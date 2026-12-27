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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.utils.PageUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.entity.ExtendData;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.enums.WithdrawType;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.live.entity.LiveAgentWithdraw;
import org.springblade.im.live.entity.LiveAgentWithdrawDetail;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.enums.AgentLiveWithdrawStatusEnum;
import org.springblade.im.live.enums.AgentWithdrawCheckoutPeriod;
import org.springblade.im.live.vo.LiveAgentWithdrawDetailVO;
import org.springblade.im.live.vo.LiveAgentWithdrawVO;
import org.springblade.im.live.vo.VoiceChatUserVO;
import org.springblade.im.mapper.LiveAgentWithdrawMapper;
import org.springblade.im.model.excel.LiveAgentWithdrawAdminExcelVo;
import org.springblade.im.model.excel.LiveAgentWithdrawDetailExcelVo;
import org.springblade.im.model.excel.LiveAgentWithdrawExcelVo;
import org.springblade.im.model.vo.WithdrawDetailDTO;
import org.springblade.im.service.*;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 直播声聊代理商提现 服务实现类
 *
 * @author BladeX
 * @since 2021-06-24
 */
@Slf4j
@Service
public class LiveAgentWithdrawServiceImpl extends ServiceImpl<LiveAgentWithdrawMapper, LiveAgentWithdraw> implements ILiveAgentWithdrawService {

	@Autowired
	private IWalletService walletService;

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private ILiveUserService liveUserService;

	@Autowired
	private ILiveConsumptionRecordService liveConsumptionRecordService;

	@Autowired
	private IVoiceChatUserService voiceChatUserService;

	@Autowired
	private IVoiceChatRecordService voiceChatRecordService;

	@Autowired
	private ILiveAgentService liveAgentService;

	@Autowired
	private ILiveAgentWithdrawDetailService liveAgentWithdrawDetailService;

	@Autowired
	private IFinanceClient financeClient;


	@Override
	public IPage<LiveAgentWithdrawVO> selectLiveAgentWithdrawPage(IPage<LiveAgentWithdrawVO> page, Wrapper<LiveAgentWithdraw> queryWrapper) {
		return page.setRecords(baseMapper.selectLiveAgentWithdrawPage(page, queryWrapper));
	}

	@Override
	public R submit(LiveAgentWithdraw liveAgentWithdraw) {
		LiveAgentWithdraw withdraw = this.getById(liveAgentWithdraw.getId());
		if (Func.isEmpty(withdraw)) {
			return R.fail("結賬單號不存在");
		}
		if (!ReviewStatus.ING.getCode().equals(withdraw.getStatus())) {
			return R.fail("結賬已處理");
		}
		LocalDateTime now = LocalDateTime.now();
		if (AgentLiveWithdrawStatusEnum.出款中.getCode().equals(liveAgentWithdraw.getStatus())) {
			liveAgentWithdraw.setRealAmount(liveAgentWithdraw.getWithdrawAmount().add(liveAgentWithdraw.getGuaranteedAmount()));
		}
		if (AgentLiveWithdrawStatusEnum.不通過.getCode().equals(liveAgentWithdraw.getStatus())) {
			liveAgentWithdraw.setCompleteTime(now);
		}
		liveAgentWithdraw.setReviewTime(now);
		return R.status(this.updateById(liveAgentWithdraw));

	}

	@Override
	public IPage<LiveAgentWithdrawDetailVO> selectWithdrawDetailList(IPage<Map<String, Object>> page, Integer withdrawType, WithdrawDetailDTO withdrawDetailDTO) {
		if (WithdrawType.LIVE.value == withdrawType) {
			return PageUtil.toPage(page, selectLiveWithdrawDetailList(withdrawDetailDTO));
		} else {
			return PageUtil.toPage(page, selectVoiceChatWithdrawDetailList(withdrawDetailDTO));
		}
	}

	/**
	 * 直播提现详情
	 * @param withdrawDetailDTO
	 * @return
	 */
	private List<LiveAgentWithdrawDetailVO> selectLiveWithdrawDetailList(WithdrawDetailDTO withdrawDetailDTO) {
		List<LiveUser> anchorUserList = liveUserService.getAgentAnchorUserList(withdrawDetailDTO.getAgentId(), withdrawDetailDTO.getUserId(), withdrawDetailDTO.getUserName());
		if (anchorUserList.isEmpty()) {
			return new ArrayList<>();
		}
		Map<Long, String> map = anchorUserList.stream().collect(Collectors.toMap(LiveUser::getUserId, LiveUser::getUserName));
		List<LiveAgentWithdrawDetail> list = liveAgentWithdrawDetailService.list(Wrappers.<LiveAgentWithdrawDetail>lambdaQuery()
			.eq(LiveAgentWithdrawDetail::getWithdrawId, withdrawDetailDTO.getWithdrawId())
			.eq(LiveAgentWithdrawDetail::getWithdrawType, WithdrawType.LIVE.value)
			.eq(LiveAgentWithdrawDetail::getAgentId, withdrawDetailDTO.getAgentId()));
		List<LiveAgentWithdrawDetailVO> liveAgentWithdrawDetailVOList = new ArrayList<>();
		LiveAgentWithdrawDetailVO liveAgentWithdrawDetailVO = null;
		for (LiveAgentWithdrawDetail objectMap : list) {
			liveAgentWithdrawDetailVO = new LiveAgentWithdrawDetailVO();
			BeanUtil.copy(objectMap, liveAgentWithdrawDetailVO);
			liveAgentWithdrawDetailVO.setNickName(map.get(objectMap.getUserId()));
			liveAgentWithdrawDetailVOList.add(liveAgentWithdrawDetailVO);
		}
		return liveAgentWithdrawDetailVOList;
	}

	/**
	 * 声聊提现详情
	 * @param withdrawDetailDTO
	 * @return
	 */
	private List<LiveAgentWithdrawDetailVO> selectVoiceChatWithdrawDetailList(WithdrawDetailDTO withdrawDetailDTO) {
		List<VoiceChatUserVO> voiceChatUserList = voiceChatUserService.getAgentVoiceChatUserList(withdrawDetailDTO.getAgentId(), withdrawDetailDTO.getUserId(), withdrawDetailDTO.getUserName());
		if (voiceChatUserList.isEmpty()) {
			return new ArrayList<>();
		}
		Map<Long, String> map = voiceChatUserList.stream().collect(Collectors.toMap(VoiceChatUserVO::getUserId, VoiceChatUserVO::getNickName));
		List<LiveAgentWithdrawDetail> list = liveAgentWithdrawDetailService.list(Wrappers.<LiveAgentWithdrawDetail>lambdaQuery()
			.eq(LiveAgentWithdrawDetail::getWithdrawId, withdrawDetailDTO.getWithdrawId())
			.eq(LiveAgentWithdrawDetail::getWithdrawType, WithdrawType.VOICE.value)
			.eq(LiveAgentWithdrawDetail::getAgentId, withdrawDetailDTO.getAgentId()));
		List<LiveAgentWithdrawDetailVO> liveAgentWithdrawDetailVOList = new ArrayList<>();
		LiveAgentWithdrawDetailVO liveAgentWithdrawDetailVO = null;
		for (LiveAgentWithdrawDetail objectMap : list) {
			liveAgentWithdrawDetailVO = new LiveAgentWithdrawDetailVO();
			BeanUtil.copy(objectMap, liveAgentWithdrawDetailVO);
			liveAgentWithdrawDetailVO.setNickName(map.get(objectMap.getUserId()));
			liveAgentWithdrawDetailVOList.add(liveAgentWithdrawDetailVO);
		}
		return liveAgentWithdrawDetailVOList;
	}

	@Override
	@GlobalTransactional
	public R automaticAgentLiveSettlement(Integer withdrawType, Integer checkoutPeriod, String date) {
		String value = ParamCache.getValue(SysConfigEnum.直播钻石提现比值.getCode());
		if (Func.isBlank(value)) {
			return R.fail("配置错误");
		}
		BigDecimal ratio = new BigDecimal(value);
		if (BigDecimal.ZERO.compareTo(ratio) == 0) {
			return R.fail("配置错误");
		}
		LocalDate now;
		if (Func.isNotBlank(date)) {
			now = LocalDate.parse(date);
		} else {
			now = LocalDate.now();
		}
		String withdrawScope = getWithdrawScope(checkoutPeriod, now);
		if (Func.isBlank(withdrawScope)) {
			return R.fail("结算范围错误");
		}
		String[] split = Func.split(withdrawScope, "~");
		String startTime = split[0];
		String endTime = split[1];
		List<LiveAgent> agentList = liveAgentService.getLiveAgentList(withdrawType,checkoutPeriod, IsEnable.enabled.getCode());
		for (LiveAgent liveAgent : agentList) {
			List<Long> agentAnchorList = getAgentAnchorList(withdrawType, liveAgent.getUserId());
			if (agentAnchorList.isEmpty() || agentAnchorList.size() == 0) {
				log.info("代理商：{}没有下线主播", liveAgent.getUserId());
				continue;
			}
			// 总收益
			BigDecimal totalRevenue = getTotalRevenue(withdrawType, agentAnchorList, startTime, endTime);
			if (BigDecimal.ZERO.compareTo(totalRevenue) >= 0) {
				log.info("代理商：{}没有收益不结算", liveAgent.getUserId());
				continue;
			}
			BigDecimal userHandlingFee = liveAgent.getPlatformCommission();
			// 计算手续费
			BigDecimal handlingFee = BigDecimal.ZERO;
			if (Objects.nonNull(userHandlingFee)) {
				// 手续费 比例
				BigDecimal scale = MoneyFormatUtils.div(userHandlingFee, new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
				handlingFee = MoneyFormatUtils.mul(totalRevenue, scale, MoneyFormatUtils.MONEY_PRECISION, BigDecimal.ROUND_HALF_UP);
			}
			// 计算比值
			BigDecimal diamond = MoneyFormatUtils.sub(totalRevenue, handlingFee, MoneyFormatUtils.MONEY_PRECISION);

			// 实际提现金额
			BigDecimal realAmount = MoneyFormatUtils.mul(diamond, ratio, 0, BigDecimal.ROUND_HALF_UP);

			ExtendData extendData = new ExtendData();
			extendData.setBankName(liveAgent.getBankName());
			extendData.setBankBranch(liveAgent.getBankBranchName());
			extendData.setAccount(liveAgent.getAccount());
			extendData.setPayee(liveAgent.getPayee());

			LiveAgentWithdraw liveAgentWithdraw = new LiveAgentWithdraw();
			liveAgentWithdraw.setUserId(liveAgent.getUserId());
			liveAgentWithdraw.setExtendData(Func.toJson(extendData));
			liveAgentWithdraw.setAmount(totalRevenue);
			liveAgentWithdraw.setWithdrawAmount(realAmount);
			liveAgentWithdraw.setHandlingFee(handlingFee);
			liveAgentWithdraw.setPayType(1);
			liveAgentWithdraw.setStatus(ReviewStatus.ING.getCode());
			liveAgentWithdraw.setRemark("");
			liveAgentWithdraw.setCreateTime(LocalDateTime.now());
			liveAgentWithdraw.setUpdateTime(LocalDateTime.now());
			liveAgentWithdraw.setWithdrawType(withdrawType);
			liveAgentWithdraw.setRealAmount(BigDecimal.ZERO);
			liveAgentWithdraw.setGuaranteedAmount(BigDecimal.ZERO);
			liveAgentWithdraw.setCheckoutPeriod(checkoutPeriod);
			liveAgentWithdraw.setExchangeRate(ratio);
			liveAgentWithdraw.setWithdrawScope(withdrawScope);
			this.save(liveAgentWithdraw);

			log.info("代理商：{}开始提现, 总收益：{}, 钻石：{}, 手续费：{}, 提现金额：{}", liveAgent.getUserId(), totalRevenue, diamond, handlingFee, realAmount);

			// 处理下线资金
			processOfflineFunds(liveAgent.getUserId(), agentAnchorList, startTime, endTime, withdrawType, liveAgentWithdraw.getId().toString());
		}
		return R.status(true);
	}


	/**
	 * 处理下线资金
	 * @param agentId
	 * @param anchorList
	 * @param startTime
	 * @param endTime
	 * @param withdrawType
	 * @param recordId
	 */
	public void processOfflineFunds(Long agentId, List<Long> anchorList, String startTime, String endTime, Integer withdrawType, String recordId) {
		WalletAccountEnum walletAccount;
		MoneyTypeEnum moneyType;
		List<Map<String, Object>> offlineList;
		if (WithdrawType.LIVE.value == withdrawType) {
			walletAccount = WalletAccountEnum.直播钻石账户;
			moneyType = MoneyTypeEnum.代理商直播钻石提现支出;
			offlineList = liveConsumptionRecordService.getAgentAnchorUserDiamondConsumptionList(anchorList, startTime, endTime);
		} else {
			walletAccount = WalletAccountEnum.声聊账户;
			moneyType = MoneyTypeEnum.代理商声聊钻石提现支出;
			offlineList = voiceChatRecordService.getAgentVoiceChatUserConsumptionList(anchorList, startTime, endTime);
		}
		List<LiveAgentWithdrawDetail> list = new ArrayList<>();
		for (Map<String, Object> map : offlineList) {
			Long anchorId = Func.toLong(map.get("userId"));
			BigDecimal total = new BigDecimal(Func.toStr(map.get("total")));
			String content = "代理商直播鑽石提現：" + MoneyFormatUtils.toString(total);
			R<Long> transaction = financeClient.singleTransaction(anchorId, anchorId, total, content, recordId, IncomeAndExpenses.支出.getCode(), walletAccount.getCode(), moneyType.getCode());
			if (!transaction.isSuccess()) {
				throw new ServiceException("代理商直播钻石提現扣除失败");
			}
			log.info("代理商:{}, 主播：{}, {}钻石提现：{}", agentId, anchorId, WithdrawType.getEnumByCode(withdrawType).name(),  total);
			LiveAgentWithdrawDetail liveAgentWithdrawDetail = new LiveAgentWithdrawDetail();
			liveAgentWithdrawDetail.setUserId(anchorId);
			liveAgentWithdrawDetail.setAmount(total);
			liveAgentWithdrawDetail.setAgentId(agentId);
			liveAgentWithdrawDetail.setWithdrawId(recordId);
			liveAgentWithdrawDetail.setWithdrawType(withdrawType);
			liveAgentWithdrawDetail.setWithdrawScope(startTime + "~" + endTime);
			list.add(liveAgentWithdrawDetail);
		}
		if (list.size() > 0) {
			liveAgentWithdrawDetailService.saveBatch(list);
			if (WithdrawType.LIVE.value == withdrawType) {
				liveConsumptionRecordService.updateWithdrawStatus(anchorList, startTime, endTime);
			} else {
				voiceChatRecordService.updateWithdrawStatus(anchorList, startTime, endTime);
			}
		}
	}

	/**
	 * 获取结算范围
	 * @param checkoutPeriod
	 * @param now
	 * @return
	 */
	@Override
	public String getWithdrawScope(Integer checkoutPeriod, LocalDate now) {
		LocalDate firstMonth = null;
		LocalDate lastMonth = null;
		switch (checkoutPeriod) {
			case 1:
				now = now.minusDays(1);
				LocalDate monday = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
				LocalDate sunday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
				return DateUtils.formatDate(monday) + "~" + DateUtils.formatDate(sunday);
			case 2:
				int day = now.getDayOfMonth();
				if (day == 1) {
					firstMonth = now.withDayOfMonth(16);
					lastMonth = now.with(TemporalAdjusters.lastDayOfMonth());
				}
				if (day == 16) {
					firstMonth = now.with(TemporalAdjusters.firstDayOfMonth());
					lastMonth = now.withDayOfMonth(15);
				}
				if (Func.isEmpty(firstMonth) || Func.isEmpty(lastMonth)) {
					return "";
				}
				return DateUtils.formatDate(firstMonth) + "~" + DateUtils.formatDate(lastMonth);
			case 3:
				now = now.minusDays(1);
				firstMonth = now.with(TemporalAdjusters.firstDayOfMonth());
				lastMonth = now.with(TemporalAdjusters.lastDayOfMonth());
				return DateUtils.formatDate(firstMonth) + "~" + DateUtils.formatDate(lastMonth);
			default:
				return "";
		}
	}

	private List<Long> getAgentAnchorList(Integer withdrawType, Long agentId) {
		List<Long> agentAnchorList;
		if (WithdrawType.LIVE.value == withdrawType) {
			agentAnchorList = liveUserService.getAgentAnchorList(agentId);
		} else {
			agentAnchorList = voiceChatUserService.getAgentAnchorList(agentId);
		}
		return agentAnchorList;
	}

	private BigDecimal getTotalRevenue(Integer withdrawType, List<Long> anchorList, String startTime, String endTime) {
		BigDecimal totalRevenue;
		if (WithdrawType.LIVE.value == withdrawType) {
			totalRevenue = liveConsumptionRecordService.countAgentAnchorUserDiamondConsumption(anchorList, startTime, endTime);
		} else {
			totalRevenue = voiceChatRecordService.countAgentVoiceChatUserConsumption(anchorList, startTime, endTime);
		}
		return totalRevenue;
	}

	@Override
	public List<LiveAgentWithdrawExcelVo> exportLiveAgentWithdraw(Wrapper<LiveAgentWithdraw> queryWrapper) {
		List<LiveAgentWithdraw> list = this.list(queryWrapper);
		List<LiveAgentWithdrawExcelVo> excelVos = new LinkedList<>();
		list.stream().forEach(item -> {
			LiveAgentWithdrawExcelVo liveAgentWithdrawExcelVo = new LiveAgentWithdrawExcelVo();
			BeanUtil.copy(item, liveAgentWithdrawExcelVo);
			liveAgentWithdrawExcelVo.setStatus(AgentLiveWithdrawStatusEnum.acquireByCode(item.getStatus()).getValue());
			excelVos.add(liveAgentWithdrawExcelVo);
		});
		return excelVos;
	}

	@Override
	public List<LiveAgentWithdrawAdminExcelVo> exportLiveAgentWithdrawAdmin(Wrapper<LiveAgentWithdraw> queryWrapper) {
		List<LiveAgentWithdraw> list = this.list(queryWrapper);
		List<LiveAgentWithdrawAdminExcelVo> excelVos = new LinkedList<>();
		list.stream().forEach(item -> {
			LiveAgentWithdrawAdminExcelVo liveAgentWithdrawExcelVo = new LiveAgentWithdrawAdminExcelVo();
			BeanUtil.copy(item, liveAgentWithdrawExcelVo);
			if (Func.isNotBlank(item.getExtendData())) {
				ExtendData extendData = JSONObject.parseObject(item.getExtendData(), ExtendData.class);
				liveAgentWithdrawExcelVo.setAccount(extendData.getAccount());
				liveAgentWithdrawExcelVo.setBankName(extendData.getBankName());
				liveAgentWithdrawExcelVo.setBankBranch(extendData.getBankBranch());
				liveAgentWithdrawExcelVo.setPayee(extendData.getPayee());
			}
			liveAgentWithdrawExcelVo.setStatus(AgentLiveWithdrawStatusEnum.acquireByCode(item.getStatus()).getValue());
			liveAgentWithdrawExcelVo.setCheckoutPeriod(AgentWithdrawCheckoutPeriod.acquireByCode(item.getCheckoutPeriod()).getValue());
			excelVos.add(liveAgentWithdrawExcelVo);
		});
		return excelVos;
	}

	@Override
	public List<LiveAgentWithdrawDetailExcelVo> exportLiveAgentWithdrawDetail(Integer withdrawType, WithdrawDetailDTO withdrawDetailDTO) {
		List<LiveAgentWithdrawDetailVO> list;
		if (WithdrawType.LIVE.value == withdrawType) {
			list = selectLiveWithdrawDetailList(withdrawDetailDTO);
		} else {
			list = selectVoiceChatWithdrawDetailList(withdrawDetailDTO);
		}
		List<LiveAgentWithdrawDetailExcelVo> excelVos = new LinkedList<>();
		list.stream().forEach(item -> {
			LiveAgentWithdrawDetailExcelVo liveAgentWithdrawDetailExcelVo = new LiveAgentWithdrawDetailExcelVo();
			liveAgentWithdrawDetailExcelVo.setUserId(item.getUserId());
			liveAgentWithdrawDetailExcelVo.setNickName(item.getNickName());
			liveAgentWithdrawDetailExcelVo.setWithdrawScope(item.getWithdrawScope());
			liveAgentWithdrawDetailExcelVo.setTotal(item.getAmount());
			excelVos.add(liveAgentWithdrawDetailExcelVo);
		});
		return excelVos;
	}

	public static void main(String[] args) {
		String withdrawScope = new LiveAgentWithdrawServiceImpl().getWithdrawScope(4, LocalDate.now());
		System.out.println(withdrawScope);
	}
}
