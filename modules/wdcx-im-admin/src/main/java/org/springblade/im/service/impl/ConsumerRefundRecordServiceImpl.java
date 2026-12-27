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
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.ConsumerRefundRecord;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.vo.ConsumerRefundRecordVO;
import org.springblade.im.live.enums.DiamondWithdrawStatus;
import org.springblade.im.mapper.ConsumerRefundRecordMapper;
import org.springblade.im.service.IConsumerRefundRecordService;
import org.springblade.im.service.IConsumerTransferRecordService;
import org.springblade.im.service.IWalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 消费退款记录 服务实现类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Service
public class ConsumerRefundRecordServiceImpl extends ServiceImpl<ConsumerRefundRecordMapper, ConsumerRefundRecord> implements IConsumerRefundRecordService {

	@Autowired
	private IConsumerTransferRecordService consumerTransferRecordService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private IWalletService walletService;

	@Override
	public IPage<ConsumerRefundRecordVO> selectConsumerRefundRecordPage(IPage<ConsumerRefundRecordVO> page, ConsumerRefundRecordVO consumerRefundRecord) {
		return page.setRecords(baseMapper.selectConsumerRefundRecordPage(page, consumerRefundRecord));
	}

	@Override
	@GlobalTransactional
	public R processRefund(ConsumerRefundRecord consumerRefundRecord) {
		if (consumerRefundRecord.getRefundStatus() == 1) {
			Long orderNo = consumerRefundRecord.getOrderNo();
			ConsumerTransferRecord consumerTransferRecord = consumerTransferRecordService.getById(orderNo);
			if (Func.isNull(consumerTransferRecord)) {
				return R.fail("消費記錄不存在");
			}
			BigDecimal money = walletService.getMoney(consumerRefundRecord.getBusinessId());
			if (money.compareTo(consumerRefundRecord.getRefundMoney()) < 0) {
				return R.fail("商家餘額不足");
			}
			R<Long> transaction = financeClient.singleTransaction(consumerRefundRecord.getBusinessId(), consumerRefundRecord.getUserId(), consumerRefundRecord.getRefundMoney(), "信用卡消費退款", consumerRefundRecord.getId().toString(), -1, WalletAccountEnum.商家账户.getCode(), MoneyTypeEnum.信用卡退款.getCode());
			if (!transaction.isSuccess()) {
				throw new ServiceException("信用卡退款扣除失败");
			}
			consumerTransferRecord.setOrderStatus(1);
			consumerTransferRecord.setUpdateTime(LocalDateTime.now());
			consumerTransferRecordService.updateById(consumerTransferRecord);
		}
		return R.status(this.updateById(consumerRefundRecord));
	}

	@Override
	public List<Map<String, Object>> getAgentBusinessUserConsumptionRefundList(List<Long> businessList, String startTime, String endTime) {
		QueryWrapper<ConsumerRefundRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(merchant_refund_money),0) as total", "business_id as userId");
		queryWrapper.lambda()
			.in(ConsumerRefundRecord::getBusinessId, businessList)
			.eq(ConsumerRefundRecord::getRefundStatus,1)
			.eq(ConsumerRefundRecord::getWithdrawStatus, 0)
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.groupBy(ConsumerRefundRecord::getBusinessId)
		;
		return this.listMaps(queryWrapper);
	}

	@Override
	public BigDecimal countAgentBusinessUserConsumption(List<Long> businessList, String startTime, String endTime) {
		QueryWrapper<ConsumerRefundRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("IFNULL(sum(merchant_refund_money),0) as total");
		queryWrapper.lambda()
			.in(ConsumerRefundRecord::getBusinessId, businessList)
			.eq(ConsumerRefundRecord::getRefundStatus,1)
			.eq(ConsumerRefundRecord::getWithdrawStatus, 0)
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
		;
		return new BigDecimal(Func.toStr(this.getMap(queryWrapper).get("total"), "0"));
	}

	@Override
	public boolean updateWithdrawStatus(List<Long> businessList, String startTime, String endTime) {
		return this.update(Wrappers.<ConsumerRefundRecord>lambdaUpdate()
			.in(ConsumerRefundRecord::getBusinessId, businessList)
			.eq(ConsumerRefundRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.set(ConsumerRefundRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

	@Override
	public boolean updateWithdrawStatus(Long business) {
		return this.update(Wrappers.<ConsumerRefundRecord>lambdaUpdate()
			.eq(ConsumerRefundRecord::getBusinessId, business)
			.eq(ConsumerRefundRecord::getWithdrawStatus, DiamondWithdrawStatus.未结算.getCode())
			.set(ConsumerRefundRecord::getWithdrawStatus, DiamondWithdrawStatus.已结算.getCode()));
	}

}
