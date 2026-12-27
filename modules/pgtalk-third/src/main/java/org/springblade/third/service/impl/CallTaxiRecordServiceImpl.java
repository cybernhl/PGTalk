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
package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.mapper.CallTaxiRecordMapper;
import org.springblade.im.third.entity.CallTaxiRecord;
import org.springblade.third.model.enums.TraState;
import org.springblade.third.service.ICallTaxiRecordService;
import org.springframework.stereotype.Service;

/**
 * 大車隊叫車記錄 服务实现类
 *
 * @author BladeX
 * @since 2021-12-08
 */
@Service
public class CallTaxiRecordServiceImpl extends ServiceImpl<CallTaxiRecordMapper, CallTaxiRecord> implements ICallTaxiRecordService {

	@Override
	public PgPage<CallTaxiRecord> getOrderList(Long userId, PageDTO pageDTO) {
		IPage<CallTaxiRecord> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(this.page(page, Wrappers.<CallTaxiRecord>lambdaQuery()
			.eq(CallTaxiRecord::getUserId, userId).orderByDesc(CallTaxiRecord::getCreateTime)));
	}

	@Override
	public CallTaxiRecord getCallTaxiOrder(Long userId, String orderId) {
		return this.lambdaQuery().eq(CallTaxiRecord::getUserId, userId).eq(CallTaxiRecord::getOrderId, orderId).one();
	}

	@Override
	public CallTaxiRecord getCallTaxiOrder(String orderId) {
		return this.lambdaQuery().eq(CallTaxiRecord::getOrderId, orderId).one();
	}

	@Override
	public boolean existUndoneCallTaxiOrder(Long userId) {
		return this.lambdaQuery().eq(CallTaxiRecord::getUserId, userId).in(CallTaxiRecord::getTraState, TraState.搜車中.getTraState(), TraState.等車中.getTraState(), TraState.任務進行中.getTraState()).count() > 0;
	}

	@Override
	public CallTaxiRecord getLastItineraryOrder(Long userId) {
		return this.lambdaQuery().eq(CallTaxiRecord::getUserId, userId)
			.in(CallTaxiRecord::getTraState, TraState.搜車中.getTraState(), TraState.等車中.getTraState(), TraState.任務進行中.getTraState()).orderByDesc(CallTaxiRecord::getCreateTime).last("Limit 1").one();
	}
}
