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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.utils.Result;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.dto.SinopacActiveRequestStatusDTO;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.feign.ICreditCardApiClient;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.props.SinopacCreditCardConfig;
import org.springblade.creditcard.vo.CreditCardConsumerRecordVO;
import org.springblade.creditcard.vo.SinopacCreditCardCallbackVO;
import org.springblade.im.common.PayStatus;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.excel.CreditCardConsumerRecordExcelVo;
import org.springblade.im.mapper.CreditCardConsumerRecordMapper;
import org.springblade.im.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.service.ICreditCardConsumerRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 信用卡消费记录 服务实现类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Slf4j
@Service
public class CreditCardConsumerRecordServiceImpl extends ServiceImpl<CreditCardConsumerRecordMapper, CreditCardConsumerRecord> implements ICreditCardConsumerRecordService {

	@Autowired
	private SinopacCreditCardConfig sinopacCreditCardConfig;

	@Autowired
	private ICreditCardConsumerDetailRecordService cardConsumerDetailRecordService;

	@Autowired
	private CreditCardFactory creditCardFactory;

	@Autowired
	private ICreditCardApiClient creditCardApiClient;

	@Override
	public IPage<CreditCardConsumerRecordVO> selectCreditCardConsumerRecordPage(IPage<CreditCardConsumerRecordVO> page, Map<String, Object> creditCardConsumerRecord) {
		LambdaQueryWrapper<CreditCardConsumerRecord> queryWrapper = Condition.getQueryWrapper(creditCardConsumerRecord, CreditCardConsumerRecord.class).lambda().orderByDesc(CreditCardConsumerRecord::getCreateTime);
		return page.setRecords(baseMapper.selectCreditCardConsumerRecordPage(page, queryWrapper));
	}

	public List<CreditCardConsumerRecord> getCreditCardConsumerRecord(String creditCardType, String startTime, String endTime) {
		return this.lambdaQuery()
			.eq(CreditCardConsumerRecord::getCreditCardType, creditCardType)
			.eq(CreditCardConsumerRecord::getClearStatus, 0)
			.eq(CreditCardConsumerRecord::getOrderStatus, 0)
			.eq(CreditCardConsumerRecord::getPayStatus, 1)
			.apply("create_time BETWEEN {0} AND date_add({1},INTERVAL 1 DAY)", startTime, endTime)
			.list();
	}

	@Override
	@RedisLock("automaticGenerateSettlement")
	@Transactional(rollbackFor = Exception.class)
	public R automaticGenerateSettlement(String date, String creditCardType, Integer day) {
		if (Func.isBlank(date)) {
			LocalDate localDate = LocalDate.now().minusDays(day);
			date = DateUtils.formatDate(localDate);
		}
		List<CreditCardConsumerRecord> consumerDetailRecordList = getCreditCardConsumerRecord(creditCardType, date, date);
		LocalDateTime now = LocalDateTime.now();
		List<CreditCardConsumerDetailRecord> detailList = Lists.newLinkedList();
		List<CreditCardConsumerRecord> consumerList = Lists.newLinkedList();
		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = null;
		for (CreditCardConsumerRecord creditCardConsumerRecord : consumerDetailRecordList) {
			creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
			creditCardConsumerDetailRecord.setUserId(creditCardConsumerRecord.getUserId());
			creditCardConsumerDetailRecord.setAmount(creditCardConsumerRecord.getAmount());
			creditCardConsumerDetailRecord.setCardNumber(creditCardConsumerRecord.getCardNumber());
			creditCardConsumerDetailRecord.setAuthCode(creditCardConsumerRecord.getAuthCode());
			creditCardConsumerDetailRecord.setOrderNo(creditCardConsumerRecord.getOrderNo());
			creditCardConsumerDetailRecord.setTransactionDesc(creditCardConsumerRecord.getTransactionDesc());
			creditCardConsumerDetailRecord.setPayTime(creditCardConsumerRecord.getCreateTime());
			creditCardConsumerDetailRecord.setCreateTime(now);
			creditCardConsumerDetailRecord.setUpdateTime(now);
			creditCardConsumerDetailRecord.setTradeType(2);
			creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
			creditCardConsumerDetailRecord.setCreditCardType(creditCardConsumerRecord.getCreditCardType());
			detailList.add(creditCardConsumerDetailRecord);

			creditCardConsumerRecord.setClearStatus(1);
			creditCardConsumerRecord.setUpdateTime(now);
			consumerList.add(creditCardConsumerRecord);
		}
		int consumerSize = consumerList.size();
		if (consumerSize > 0) {
			this.updateBatchById(consumerList);
		}
		int detailSize = detailList.size();
		if (detailSize > 0) {
			cardConsumerDetailRecordService.saveBatch(detailList);
		}
		return R.status(detailSize == detailSize);
	}

	@Override
	@RedisLock("processCreditCardRefund")
	@Transactional(rollbackFor = Exception.class)
	public R processCreditCardRefund(String creditCardType) {
		List<CreditCardConsumerRecord> list = this.lambdaQuery().eq(CreditCardConsumerRecord::getCreditCardType, creditCardType).eq(CreditCardConsumerRecord::getPayStatus, 1).eq(CreditCardConsumerRecord::getOrderStatus, 1).list();
		LocalDateTime now = LocalDateTime.now();
		List<CreditCardConsumerDetailRecord> detailList = Lists.newLinkedList();
		List<CreditCardConsumerRecord> consumerList = Lists.newLinkedList();
		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = null;
		for (CreditCardConsumerRecord creditCardConsumerRecord : list) {
			try {
				Result refund = sinopacCreditCardConfig
					.refund(new CreditCardAuthDTO()
						.setAmount(creditCardConsumerRecord.getAmount()).setTransactionId(creditCardConsumerRecord.getOrderNo()).setApproveCode(creditCardConsumerRecord.getAuthCode()));
				if (!refund.isSuccess()) {
					log.error("订单号：{}，信用卡退货失败:{}", creditCardConsumerRecord.getOrderNo(), refund.getMsg());
					continue;
				}
			} catch (Exception e) {
				log.error("订单号：{}，信用卡退货请求失败:{}", creditCardConsumerRecord.getOrderNo(), e.getMessage());
				continue;
			}
			creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
			creditCardConsumerDetailRecord.setUserId(creditCardConsumerRecord.getUserId());
			creditCardConsumerDetailRecord.setAmount(creditCardConsumerRecord.getAmount());
			creditCardConsumerDetailRecord.setCardNumber(creditCardConsumerRecord.getCardNumber());
			creditCardConsumerDetailRecord.setAuthCode(creditCardConsumerRecord.getAuthCode());
			creditCardConsumerDetailRecord.setOrderNo(creditCardConsumerRecord.getOrderNo());
			creditCardConsumerDetailRecord.setTransactionDesc(creditCardConsumerRecord.getTransactionDesc());
			creditCardConsumerDetailRecord.setPayTime(creditCardConsumerRecord.getCreateTime());
			creditCardConsumerDetailRecord.setCreateTime(now);
			creditCardConsumerDetailRecord.setUpdateTime(now);
			creditCardConsumerDetailRecord.setTradeType(3);
			creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
			creditCardConsumerDetailRecord.setCreditCardType(creditCardConsumerRecord.getCreditCardType());
			detailList.add(creditCardConsumerDetailRecord);

			creditCardConsumerRecord.setPayStatus(2);
			creditCardConsumerRecord.setUpdateTime(now);
			consumerList.add(creditCardConsumerRecord);
		}
		int consumerSize = consumerList.size();
		if (consumerSize > 0) {
			this.updateBatchById(consumerList);
		}
		int detailSize = detailList.size();
		if (detailSize > 0) {
			cardConsumerDetailRecordService.saveBatch(detailList);
		}
		return R.status(detailSize == detailSize);
	}

	@Override
	public List<CreditCardConsumerRecordExcelVo> exportCreditCardConsumerRecord(Map<String, Object> creditCardConsumerRecord) {
		LambdaQueryWrapper<CreditCardConsumerRecord> queryWrapper = Condition.getQueryWrapper(creditCardConsumerRecord, CreditCardConsumerRecord.class).lambda().orderByDesc(CreditCardConsumerRecord::getCreateTime);
		List<CreditCardConsumerRecordExcelVo> creditCardConsumerRecordExcelVos = baseMapper.exportCreditCardConsumerRecord(queryWrapper);
		creditCardConsumerRecordExcelVos.stream().forEach(item -> {
			item.setOrderType(item.getTransactionDesc());
			if (PayStatus.NO_PAY.getCode() == Func.toInt(item.getPayStatus())) {
				item.setPayStatus("待支付");
			}
			if (PayStatus.SUCCESS.getCode() == Func.toInt(item.getPayStatus())) {
				item.setPayStatus("支付成功");
			}
			if (PayStatus.ERROR.getCode() == Func.toInt(item.getPayStatus())) {
				item.setPayStatus("支付失敗");
			}
			if (PayStatus.CANCEL.getCode() == Func.toInt(item.getPayStatus())) {
				item.setPayStatus("支付取消");
			}
		});
		return creditCardConsumerRecordExcelVos;
	}

	@Override
	public R activeRequestStatus(CreditCardConsumerRecord creditCardConsumerRecord) {
		Result<CreditCardCallbackVO> creditCardCallbackVOResult = creditCardFactory.getCreditCardService(creditCardConsumerRecord.getCreditCardType()).activeRequestStatus(creditCardConsumerRecord.getOrderNo());
		OrderType orderType = OrderType.acquireByCode(creditCardConsumerRecord.getOrderType());
		SinopacActiveRequestStatusDTO sinopacActiveRequestStatusDTO = new SinopacActiveRequestStatusDTO();
		sinopacActiveRequestStatusDTO.setOrderType(orderType.name());
		sinopacActiveRequestStatusDTO.setCreditCardType(creditCardConsumerRecord.getCreditCardType());
		sinopacActiveRequestStatusDTO.setCode(creditCardCallbackVOResult.getCode());
		sinopacActiveRequestStatusDTO.setMsg(creditCardCallbackVOResult.getMsg());
		sinopacActiveRequestStatusDTO.setCreditCardCallbackVO(BeanUtil.copy(creditCardCallbackVOResult.getData(), SinopacCreditCardCallbackVO.class));
		return creditCardApiClient.sinopacActiveRequestStatus(sinopacActiveRequestStatusDTO);
	}
}
