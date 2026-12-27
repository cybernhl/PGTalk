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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.ReviewStatus;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.*;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.live.entity.LiveWithdraw;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.enums.LiveCurrencyType;
import org.springblade.im.live.vo.LiveWithdrawVO;
import org.springblade.im.mapper.LiveWithdrawMapper;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 直播提现 服务实现类
 *
 * @author BladeX
 * @since 2021-01-20
 */
@Slf4j
@Service
public class LiveWithdrawServiceImpl extends ServiceImpl<LiveWithdrawMapper, LiveWithdraw> implements ILiveWithdrawService {

	@Autowired
	private IWalletService walletService;

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private IUserService userService;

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
	private IFinanceClient financeClient;

	@Override
	public IPage<LiveWithdrawVO> selectLiveWithdrawPage(IPage<LiveWithdrawVO> page, LiveWithdrawVO liveWithdraw) {
		return page.setRecords(baseMapper.selectLiveWithdrawPage(page, liveWithdraw));
	}

	@Override
	@RedisLock(value = "UpdateLiveWithdraw:", param = "#withdraw.id")
	@GlobalTransactional
	public R submit(LiveWithdraw withdraw) {
		LiveWithdraw service = this.getById(withdraw.getId());
		if (Func.isEmpty(service)) {
			return R.status(false);
		}
		if (!service.getStatus().equals(WithdrawStatusEnum.待审核.getCode())) {
			return R.status(false);
		}
		withdraw.setCompleteTime(LocalDateTime.now());
		withdraw.setUpdateTime(LocalDateTime.now());
		boolean flag = this.updateById(withdraw);
		if (flag) {
			if (ReviewStatus.FILE.getCode().equals(service.getStatus())) {
				failureHandling(service, withdraw.getRemark());
			}
			if (ReviewStatus.SUCCESS.getCode().equals(service.getStatus())) {
				ImUser user = userService.getById(service.getUserId());
				processingHandlingFee(service.getId(), service.getUserId(), user.getNickName(), service.getAmount(), service.getHandlingFee(), WithdrawType.getEnumByCode(withdraw.getWithdrawType()), service.getCurrencyType());
			}
		}
		return R.status(flag);
	}

	private void failureHandling(LiveWithdraw liveWithdraw, String remark) {
		BigDecimal amount = liveWithdraw.getAmount();
		WalletAccountEnum walletAccountEnum = null;
		Integer moneyType = null;
		if (LiveCurrencyType.PGP.getCode() == liveWithdraw.getCurrencyType() && WithdrawType.LIVE.value ==  liveWithdraw.getWithdrawType()) {
			walletAccountEnum = WalletAccountEnum.直播账户;
			moneyType = MoneyTypeEnum.直播提现退回.getCode();
		}
		if (LiveCurrencyType.钻石.getCode() == liveWithdraw.getCurrencyType() && WithdrawType.LIVE.value ==  liveWithdraw.getWithdrawType()) {
			walletAccountEnum = WalletAccountEnum.直播钻石账户;
			moneyType = MoneyTypeEnum.直播钻石提现退回.getCode();
		}
		if (WithdrawType.VOICE.value == liveWithdraw.getWithdrawType()) {
			walletAccountEnum = WalletAccountEnum.声聊账户;
			moneyType = MoneyTypeEnum.声聊钻石提现退回.getCode();
		}
		if (Func.isEmpty(walletAccountEnum) || Func.isEmpty(moneyType)) {
			return;
		}
		Long userId = liveWithdraw.getUserId();
		R<Long> transaction = financeClient.singleTransaction(userId, userId, amount, remark, liveWithdraw.getId().toString(), IncomeAndExpenses.收入.getCode(), walletAccountEnum.getCode(), moneyType);
		if (!transaction.isSuccess()) {
			throw new ServiceException("提现退回失败");
		}
	}

	private void processingHandlingFee(Long id, long userId, String nickName, BigDecimal amount, BigDecimal fee, WithdrawType withdrawType, Integer currencyType) {
		if (BigDecimal.ZERO.compareTo(fee) >= 0) {
			return;
		}
		String sysConfigValue = "";
		WalletAccountEnum walletAccountEnum = null;
		Integer moneyType = null;
		if (withdrawType == WithdrawType.LIVE) {
			sysConfigValue = ParamCache.getValue(SysConfigEnum.直播手续费收益账号.getCode());
			if (LiveCurrencyType.PGP.getCode() == currencyType) {
				walletAccountEnum = WalletAccountEnum.商家账户;
				moneyType = MoneyTypeEnum.直播手续费收入.getCode();
			} else {
				walletAccountEnum = WalletAccountEnum.直播钻石账户;
				moneyType = MoneyTypeEnum.直播钻石手续费收入.getCode();
			}
		} else if (withdrawType == WithdrawType.VOICE) {
			sysConfigValue = ParamCache.getValue(SysConfigEnum.声聊手续费收益账号.getCode());
			walletAccountEnum = WalletAccountEnum.声聊账户;
			moneyType = MoneyTypeEnum.声聊钻石手续费收入.getCode();
		}
		if (StringUtils.isBlank(sysConfigValue) || Func.isEmpty(walletAccountEnum) || Func.isEmpty(moneyType)) {
			return;
		}
		long commissionAccount = Long.parseLong(sysConfigValue);
		String remark = String.format("用戶:%s(%s)%s提現: %s, 所得手續費：%s", nickName, userId, withdrawType.name, MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(fee));
		R<Long> transaction = financeClient.singleTransaction(commissionAccount, userId, fee, remark, id.toString(), IncomeAndExpenses.收入.getCode(), walletAccountEnum.getCode(), moneyType);
		if (!transaction.isSuccess()) {
			throw new ServiceException("提现手续费划转失败");
		}
	}

	/**
	 * 自动结算
	 *
	 * @return
	 */
	@Override
	@GlobalTransactional
	public R automaticLiveSettlement(String date) {
		Boolean isEnable = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启直播钻石提现.getCode()), true);
		if (!isEnable) {
			return R.fail("未开启提现");
		}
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
		now = now.minusDays(1);
		LocalDate monday = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate sunday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
		String startTime = DateUtils.formatDate(monday);
		String endTime = DateUtils.formatDate(sunday);
		List<LiveUser> anchorList = liveUserService.getNoAgentAnchorList();
		for (LiveUser liveUser : anchorList) {
			BigDecimal money = walletService.getMoney(liveUser.getUserId(), WalletAccountEnum.直播钻石账户);
			if (BigDecimal.ZERO.compareTo(money) >= 0) {
				continue;
			}
			BigDecimal income = liveConsumptionRecordService.countAgentAnchorUserDiamondConsumption(liveUser.getUserId(), startTime, endTime);
			if (BigDecimal.ZERO.compareTo(income) >= 0) {
				continue;
			}
			if (money.compareTo(income) != 0) {
				log.error("主播：{}, 实际账户余额：{}, 实际收益余额：{}", liveUser.getUserId(), money, income);
			}
			BigDecimal userHandlingFee = liveUser.getHandlingFee();
			// 计算手续费
			BigDecimal handlingFee = BigDecimal.ZERO;
			if (Objects.nonNull(userHandlingFee)) {
				// 手续费 比例
				BigDecimal scale = MoneyFormatUtils.div(userHandlingFee, new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
				handlingFee = MoneyFormatUtils.mul(money, scale, MoneyFormatUtils.MONEY_PRECISION, BigDecimal.ROUND_HALF_UP);
			}

			// 实际钻石
			BigDecimal diamond = MoneyFormatUtils.sub(money, handlingFee, MoneyFormatUtils.MONEY_PRECISION);

			// 计算比值
			BigDecimal realAmount = MoneyFormatUtils.mul(diamond, ratio, 0, BigDecimal.ROUND_HALF_UP);

			buildWithdraw(liveUser.getUserId(), money, realAmount, handlingFee, ratio, WithdrawType.LIVE.value);

			// 刷新结算数据
			liveConsumptionRecordService.updateWithdrawStatus(liveUser.getUserId(), startTime, endTime);

			log.info("主播：{}直播提现, 钻石：{}, 实际钻石:{}, 手续费：{}, 提现金额：{}", liveUser.getUserId(), money, diamond, handlingFee, realAmount);
		}
		return R.status(true);
	}

	@Override
	@GlobalTransactional
	public R automaticVoiceChatSettlement(String date) {
		Boolean isEnable = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启声聊钻石提现.getCode()), true);
		if (!isEnable) {
			return R.fail("未开启提现");
		}
		String value = ParamCache.getValue(SysConfigEnum.声聊钻石提现比值.getCode());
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
		now = now.minusDays(1);
		LocalDate monday = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate sunday = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
		String startTime = DateUtils.formatDate(monday);
		String endTime = DateUtils.formatDate(sunday);
		Set<Long> userIds = walletService.countVoiceChatUserFunds(BigDecimal.ZERO);
		if (userIds.size() == 0) {
			return R.fail("没有主播产生收益不结算");
		}
		List<VoiceChatUser> voiceChatUserList = voiceChatUserService.getVoiceChatUserList(userIds);
		for (VoiceChatUser voiceChatUser : voiceChatUserList) {
			BigDecimal money = walletService.getMoney(voiceChatUser.getUserId(), WalletAccountEnum.声聊账户);
			if (BigDecimal.ZERO.compareTo(money) >= 0) {
				continue;
			}
			BigDecimal income = voiceChatRecordService.countAgentVoiceChatUserConsumption(voiceChatUser.getUserId(), startTime, endTime);
			if (BigDecimal.ZERO.compareTo(income) >= 0) {
				continue;
			}
			if (money.compareTo(income) != 0) {
				log.error("主播：{}, 实际账户余额：{}, 实际收益余额：{}", voiceChatUser.getUserId(), money, income);
			}
			BigDecimal userHandlingFee = voiceChatUser.getPlatformCommission();
			// 计算手续费
			BigDecimal handlingFee = BigDecimal.ZERO;
			if (Objects.nonNull(userHandlingFee)) {
				// 手续费 比例
				BigDecimal scale = MoneyFormatUtils.div(userHandlingFee, new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
				handlingFee = MoneyFormatUtils.mul(money, scale, MoneyFormatUtils.MONEY_PRECISION, BigDecimal.ROUND_HALF_UP);
			}
			// 实际钻石
			BigDecimal diamond = MoneyFormatUtils.sub(money, handlingFee, MoneyFormatUtils.MONEY_PRECISION);

			// 计算比值
			BigDecimal realAmount = MoneyFormatUtils.mul(diamond, ratio, 0, BigDecimal.ROUND_HALF_UP);

			buildWithdraw(voiceChatUser.getUserId(), money, realAmount, handlingFee, ratio, WithdrawType.VOICE.value);

			// 刷新结算数据
			voiceChatRecordService.updateWithdrawStatus(voiceChatUser.getUserId(), startTime, endTime);

			log.info("主播：{}声聊提现, 钻石：{}, 实际钻石:{}, 手续费：{}, 提现金额：{}", voiceChatUser.getUserId(), money, diamond, handlingFee, realAmount);
		}
		return R.status(true);
	}

	/**
	 * 构造提现
	 * @param userId
	 * @param amount
	 * @param realAmount
	 * @param handlingFee
	 * @param exchangeRate
	 * @param withdrawType
	 */
	private void buildWithdraw(Long userId, BigDecimal amount, BigDecimal realAmount, BigDecimal handlingFee, BigDecimal exchangeRate, Integer withdrawType) {
		R<Long> transaction = financeClient.diamondWithdrawTransaction(userId, withdrawType, amount, realAmount);
		if (!transaction.isSuccess()) {
			throw new ServiceException("钻石结算失败");
		}
		String content;
		if (WithdrawType.LIVE.value == withdrawType) {
			content = String.format("直播鑽石提現：%s, 實際到賬PGP：%s", MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(realAmount));
		} else {
			content = String.format("語音收益提現：%s, 實際到賬PGP：%s", MoneyFormatUtils.toString(amount), MoneyFormatUtils.toString(realAmount));
		}
		LocalDateTime now = LocalDateTime.now();
		LiveWithdraw liveWithdraw = new LiveWithdraw();
		liveWithdraw.setUserId(userId);
		liveWithdraw.setExtendData("");
		liveWithdraw.setAmount(amount);
		liveWithdraw.setRealAmount(realAmount);
		liveWithdraw.setHandlingFee(handlingFee);
		liveWithdraw.setPayType(0);
		liveWithdraw.setCompleteTime(now);
		liveWithdraw.setAssociateId(transaction.getData().toString());
		liveWithdraw.setStatus(ReviewStatus.SUCCESS.getCode());
		liveWithdraw.setExchangeRate(exchangeRate);
		liveWithdraw.setRemark(content);
		liveWithdraw.setCreateTime(now);
		liveWithdraw.setUpdateTime(now);
		liveWithdraw.setWithdrawType(withdrawType);
		liveWithdraw.setCurrencyType(LiveCurrencyType.钻石.getCode());
		this.save(liveWithdraw);
	}
}
