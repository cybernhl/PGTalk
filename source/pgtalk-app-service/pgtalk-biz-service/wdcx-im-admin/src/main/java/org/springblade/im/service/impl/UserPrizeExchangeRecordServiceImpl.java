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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ActivityPrizeExchange;
import org.springblade.im.activity.entity.ExchangeCondition;
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.im.finance.enums.DestTypeEnum;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.excel.UserPrizeExchangeRecordExcelVo;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.UserPrizeExchangeRecordMapper;
import org.springblade.im.service.*;
import org.springblade.im.activity.vo.UserPrizeExchangeRecordVO;
import org.springblade.system.cache.DictCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户奖品兌換记录 服务实现类
 *
 * @author BladeX
 * @since 2020-05-09
 */
@Service
@AllArgsConstructor
public class UserPrizeExchangeRecordServiceImpl extends ServiceImpl<UserPrizeExchangeRecordMapper, UserPrizeExchangeRecord> implements IUserPrizeExchangeRecordService {

	private IUserActivityPrizeService userActivityPrizeService;

	private IWalletService walletService;

	private IWalletHistoryService walletHistoryService;

	private IActivityPrizeExchangeService activityPrizeExchangeService;

	private IMohistService mohistService;

	private IFinanceClient financeClient;


	@Override
	public IPage<UserPrizeExchangeRecordVO> selectUserPrizeExchangeRecordPage(IPage<UserPrizeExchangeRecordVO> page, UserPrizeExchangeRecordVO userPrizeExchangeRecord) {
		return page.setRecords(baseMapper.selectUserPrizeExchangeRecordPage(page, userPrizeExchangeRecord));
	}

	/**
	 * 審核兌換
	 *
	 * @author Tyd
	 * @date 2020/5/11 10:42
	 */
	@Override
	@GlobalTransactional
	public R auditExchange(UserPrizeExchangeRecord userPrizeExchangeRecord) {

		UserPrizeExchangeRecord prizeExchangeRecord = this.getById(userPrizeExchangeRecord.getId());

		if (Func.isEmpty(prizeExchangeRecord)) {
			return R.fail("兌獎記錄不存在");
		}

		if (prizeExchangeRecord.getStatus() != 0) {
			return R.fail("請勿重複處理");
		}

		if (userPrizeExchangeRecord.getStatus() != 0) {
			userPrizeExchangeRecord.setCompleteTime(DateUtil.now());
		}

		int cancel = 2;

		boolean flag = this.updateById(userPrizeExchangeRecord);
		if (!flag) {
			return R.status(false);
		}

		// 取消兌換 退回
		if (userPrizeExchangeRecord.getStatus() == cancel) {

			// 用戶活動獎品
			Long userId = prizeExchangeRecord.getUserId();
			List<UserActivityPrize> userPrizeList = userActivityPrizeService.getUserPrizeListByUserId(userId);

			// 兌換所需獎品
			List<ExchangeCondition.Prize> prizeList = prizeExchangeRecord.getExchangeCondition().getPrizes();

			List<UserActivityPrize> userActivityPrizeList = Lists.newLinkedList();

			for (ExchangeCondition.Prize prize : prizeList) {
				for (UserActivityPrize userActivityPrize : userPrizeList) {
					if (prize.getPrize().equals(userActivityPrize.getPrize())) {
						userActivityPrize.setAmount(userActivityPrize.getAmount() + prize.getAmount());
						userActivityPrizeList.add(userActivityPrize);
						break;
					}
				}
			}

			if (userActivityPrizeList.size() > 0) {
				userActivityPrizeService.updateBatchById(userActivityPrizeList);
			}

			BigDecimal price = userPrizeExchangeRecord.getPrice();

			if (price.compareTo(BigDecimal.ZERO) > 0) {

				R<Long> transaction = financeClient.singleTransaction(userId, userId, price, userPrizeExchangeRecord.getPrizeName(), userPrizeExchangeRecord.getId().toString(), IncomeAndExpenses.收入.getCode(), WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.兑换退还.getCode());
				if (!transaction.isSuccess()) {
					throw new ServiceException("兑换退回失败");
				}
			}

			// 退回
			ActivityPrizeExchange prizeExchange = activityPrizeExchangeService.getById(userPrizeExchangeRecord.getPrizeId());
			prizeExchange.setRemainNum(prizeExchange.getRemainNum() + 1);
			boolean update = activityPrizeExchangeService.updateById(prizeExchange);
			if (!update) {
				throw new ServiceException("兑换退回失败");
			}
		} else if (userPrizeExchangeRecord.getStatus() == 1) {
			if (Func.isNotEmpty(userPrizeExchangeRecord.getPrice()) && userPrizeExchangeRecord.getPrice().compareTo(BigDecimal.ZERO) > 0) {
				mohistService.use(prizeExchangeRecord.getUserId(), prizeExchangeRecord.getId().toString(), prizeExchangeRecord.getPrice(), 2);
			}
		}

		return R.status(true);
	}

	@Override
	public List<UserPrizeExchangeRecordExcelVo> exportUserPrizeExchangeRecord(Wrapper<UserPrizeExchangeRecord> queryWrapper) {
		List<UserPrizeExchangeRecordExcelVo> userPrizeExchangeRecordExcelVoList = baseMapper.exportUserPrizeExchangeRecord(queryWrapper);
		userPrizeExchangeRecordExcelVoList.forEach(userPrizeExchangeRecord -> {
			if (Func.isNotBlank(userPrizeExchangeRecord.getExchangeCondition())) {
				List<String> list = Lists.newLinkedList();
				ExchangeCondition exchangeCondition = JSONObject.parseObject(userPrizeExchangeRecord.getExchangeCondition(), ExchangeCondition.class);
				List<ExchangeCondition.Prize> prizes = exchangeCondition.getPrizes();
				for (ExchangeCondition.Prize prize : prizes) {
					list.add(DictCache.getValue("activity_prize", prize.getPrize()) + "x" + prize.getAmount());
				}
				userPrizeExchangeRecord.setExchangeCondition(Func.join(list));
			}

			userPrizeExchangeRecord.setStatus(DictCache.getValue("activity_exchange_status", userPrizeExchangeRecord.getStatus()));
		});
		return userPrizeExchangeRecordExcelVoList;
	}

	@Override
	public List<UserPrizeExchangeRecord> getUserPrizeExchangeRecordList(Integer status) {
		return this.lambdaQuery().eq(UserPrizeExchangeRecord::getStatus, status).list();
	}
}
