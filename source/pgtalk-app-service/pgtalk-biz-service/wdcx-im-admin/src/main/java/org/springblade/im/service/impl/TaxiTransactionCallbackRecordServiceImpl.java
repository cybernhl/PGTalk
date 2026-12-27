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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.finance.entity.TaxiTransactionCallbackRecord;
import org.springblade.im.mapper.TaxiTransactionCallbackRecordMapper;
import org.springblade.im.service.ITaxiTransactionCallbackRecordService;
import org.springblade.im.finance.vo.TaxiTransactionCallbackRecordVO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 的士交易回调记录 服务实现类
 *
 * @author BladeX
 * @since 2021-02-02
 */
@Service
public class TaxiTransactionCallbackRecordServiceImpl extends ServiceImpl<TaxiTransactionCallbackRecordMapper, TaxiTransactionCallbackRecord> implements ITaxiTransactionCallbackRecordService {

	@Override
	public IPage<TaxiTransactionCallbackRecordVO> selectTaxiTransactionCallbackRecordPage(IPage<TaxiTransactionCallbackRecordVO> page, TaxiTransactionCallbackRecordVO taxiTransactionCallbackRecord) {
		return page.setRecords(baseMapper.selectTaxiTransactionCallbackRecordPage(page, taxiTransactionCallbackRecord));
	}

	/**
	 * 获取回调次数
	 * @param orderNo
	 * @return
	 */
	@Override
	public Integer getCallbackCount(String orderNo) {
		return this.count(Wrappers.<TaxiTransactionCallbackRecord>lambdaQuery().eq(TaxiTransactionCallbackRecord::getOrderNo, orderNo));
	}

	@Override
	public void saveCallbackRecord(String orderNo, String requestContent, String responseContent) {
		TaxiTransactionCallbackRecord taxiTransactionCallbackRecord = new TaxiTransactionCallbackRecord();
		taxiTransactionCallbackRecord.setOrderNo(orderNo);
		taxiTransactionCallbackRecord.setRequestContent(requestContent);
		taxiTransactionCallbackRecord.setResponseContent(responseContent);
		taxiTransactionCallbackRecord.setCreateTime(LocalDateTime.now());
		this.save(taxiTransactionCallbackRecord);
	}
}
