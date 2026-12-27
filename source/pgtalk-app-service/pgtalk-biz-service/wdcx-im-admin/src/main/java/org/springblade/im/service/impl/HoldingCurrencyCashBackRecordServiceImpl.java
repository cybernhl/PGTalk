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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.ParamConstant;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.finance.enums.DestTypeEnum;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.activity.entity.HoldingCurrencyCashBackRecord;
import org.springblade.im.excel.HoldingCurrencyCashBackRecordExcelVo;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.HoldingCurrencyCashBackRecordMapper;
import org.springblade.im.service.IHoldingCurrencyCashBackRecordService;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.service.IWalletService;
import org.springblade.im.activity.vo.HoldingCurrencyCashBackRecordVO;
import org.springblade.system.cache.ParamCache;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 持币返利记录表 服务实现类
 *
 * @author BladeX
 * @since 2020-06-12
 */
@Service
@AllArgsConstructor
public class HoldingCurrencyCashBackRecordServiceImpl extends ServiceImpl<HoldingCurrencyCashBackRecordMapper, HoldingCurrencyCashBackRecord> implements IHoldingCurrencyCashBackRecordService {

	private StringRedisTemplate stringRedisTemplate;

	private IWalletService walletService;

	private IWalletHistoryService walletHistoryService;

	private IFinanceClient financeClient;

	@Override
	public IPage<HoldingCurrencyCashBackRecordVO> selectHoldingCurrencyCashBackRecordPage(IPage<HoldingCurrencyCashBackRecordVO> page, HoldingCurrencyCashBackRecordVO holdingCurrencyCashBackRecord) {
		return page.setRecords(baseMapper.selectHoldingCurrencyCashBackRecordPage(page, holdingCurrencyCashBackRecord));
	}

	@Override
	public R generateHoldingCurrencyRebates() {

		String holdingCurrency = "HoldingCurrency";

		String value = ParamCache.getValue(ParamConstant.CASHBACK_SCALE);

		// 返利比例
		BigDecimal cashBackScale = new BigDecimal(value);

		BigDecimal realCashBackScale = cashBackScale.divide(new BigDecimal("100"));

		HashOperations<String, String, String> hashOperations = stringRedisTemplate.opsForHash();

		Map<String, String> entries = hashOperations.entries(holdingCurrency);

		List<HoldingCurrencyCashBackRecord> list = Lists.newLinkedList();

		for (Map.Entry<String, String> entry : entries.entrySet()) {

			Long userId = Long.parseLong(entry.getKey());

			BigDecimal money = new BigDecimal(entry.getValue());

			// 返利数量
			BigDecimal cashbackAmount = money.multiply(realCashBackScale).divide(new BigDecimal("365"),2, BigDecimal.ROUND_DOWN);

			if (cashbackAmount.compareTo(BigDecimal.ZERO) > 0) {
				list.add(buildHoldingCurrencyCashBackRecord(userId, money, cashbackAmount, cashBackScale));
			}

			if (list.size() >= 500) {
				this.saveBatch(list);
				list.clear();
			}
		}

		if (list.size() > 0) {
			this.saveBatch(list);
		}

		stringRedisTemplate.delete("HoldingCurrency");
		stringRedisTemplate.delete("HoldingCurrencyUser");

		return R.success("生成成功");
	}

	/**
	 * 构造返利记录
	 *
	 * @author Tyd
	 * @date 2020/6/12 16:30
	 */
	private HoldingCurrencyCashBackRecord buildHoldingCurrencyCashBackRecord(Long userId, BigDecimal holdingAmount, BigDecimal cashBackAmount, BigDecimal cashBackScale) {
		HoldingCurrencyCashBackRecord holdingCurrencyCashBackRecord = new HoldingCurrencyCashBackRecord();
		holdingCurrencyCashBackRecord.setUserId(userId);
		holdingCurrencyCashBackRecord.setHoldingAmount(holdingAmount);
		holdingCurrencyCashBackRecord.setCashBackAmount(cashBackAmount);
		holdingCurrencyCashBackRecord.setCashBackScale(cashBackScale);
		holdingCurrencyCashBackRecord.setStatus(0);
		return holdingCurrencyCashBackRecord;
	}

	/**
	 * 获取昨天返利记录
	 *
	 * @author Tyd
	 * @date 2020/6/12 17:22
	 */
	public List<HoldingCurrencyCashBackRecord> getHoldingCurrencyCashBackRecord(Integer status, String date) {
		return this.lambdaQuery().eq(HoldingCurrencyCashBackRecord::getStatus, status).apply("date_format(create_time,'%Y-%m-%d') = {0}", date).list();
	}


	@Override
	@GlobalTransactional
	public R grantHoldingCurrencyRebates() {
		Date date = DateUtil.now();
		List<HoldingCurrencyCashBackRecord> holdingCurrencyCashBackRecord = getHoldingCurrencyCashBackRecord(0, DateUtil.formatDate(date));
		for (HoldingCurrencyCashBackRecord currencyCashBackRecord : holdingCurrencyCashBackRecord) {
			handlingRebates(currencyCashBackRecord.getId());
		}
		return R.success("发放成功");
	}

	/**
	 * 处理返利
	 *
	 * @author Tyd
	 * @date 2020/6/12 17:10
	 */
	@RedisLock(value = "UpdateHoldingCurrencyCashBackRecord:", param = "#id")
	private void handlingRebates(Long id) {
		HoldingCurrencyCashBackRecord record = this.getById(id);
		if (record.getStatus() != 0) {
			return;
		}
		// 返利数量
		BigDecimal cashBackAmount = record.getCashBackAmount();
		Long userId = record.getUserId();
		String content = "持仓返利:" + cashBackAmount.toPlainString();
		R<Long> r = financeClient.singleTransaction(
			userId,
			userId,
			cashBackAmount,
			content,
			id.toString(),
			IncomeAndExpenses.收入.getCode(),
			WalletAccountEnum.普通账户.getCode(),
			MoneyTypeEnum.持仓返利.getCode());
		if (!r.isSuccess()) {
			throw new ServiceException(userId + "处理返利交易失败");
		}
		Long history = r.getData();
		record.setAssociateId(history.toString());
		record.setCompleteTime(DateUtil.now());
		record.setStatus(1);
		this.updateById(record);
	}


	@Override
	public List<HoldingCurrencyCashBackRecordExcelVo> exportHoldingCurrencyCashBackRecord(QueryWrapper<HoldingCurrencyCashBackRecord> queryWrapper) {
		List<HoldingCurrencyCashBackRecordExcelVo> holdingCurrencyCashBackRecordExcelVoList = baseMapper.exportHoldingCurrencyCashBackRecord(queryWrapper);
		holdingCurrencyCashBackRecordExcelVoList.forEach(holdingCurrencyCashBackRecord -> {
			holdingCurrencyCashBackRecord.setCashBackScale(holdingCurrencyCashBackRecord.getCashBackScale() + "%");
		});
		return holdingCurrencyCashBackRecordExcelVoList;
	}
}
