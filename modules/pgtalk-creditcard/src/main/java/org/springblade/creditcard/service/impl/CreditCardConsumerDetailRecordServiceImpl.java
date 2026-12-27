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
package org.springblade.creditcard.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.mapper.CreditCardConsumerDetailRecordMapper;
import org.springframework.stereotype.Service;

/**
 * 信用卡消费记录明细 服务实现类
 *
 * @author BladeX
 * @since 2021-09-06
 */
@Service
public class CreditCardConsumerDetailRecordServiceImpl extends ServiceImpl<CreditCardConsumerDetailRecordMapper, CreditCardConsumerDetailRecord> implements ICreditCardConsumerDetailRecordService {

	@Override
	public CreditCardConsumerDetailRecord getCreditCardConsumerDetailRecord(String associateId, Integer tradeType) {
		return this.lambdaQuery().eq(CreditCardConsumerDetailRecord::getTradeType, tradeType).eq(CreditCardConsumerDetailRecord::getAssociateId, associateId).one();
	}
}
