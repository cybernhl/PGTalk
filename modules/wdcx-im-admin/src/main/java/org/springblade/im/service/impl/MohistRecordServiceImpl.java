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

import org.springblade.im.finance.entity.MohistRecord;
import org.springblade.im.finance.vo.MohistRecordVO;
import org.springblade.im.mapper.MohistRecordMapper;
import org.springblade.im.service.IMohistRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;

/**
 * 墨攻记录 服务实现类
 *
 * @author BladeX
 * @since 2020-12-24
 */
@Service
public class MohistRecordServiceImpl extends ServiceImpl<MohistRecordMapper, MohistRecord> implements IMohistRecordService {

	@Override
	public IPage<MohistRecordVO> selectMohistRecordPage(IPage<MohistRecordVO> page, MohistRecordVO mohistRecord) {
		return page.setRecords(baseMapper.selectMohistRecordPage(page, mohistRecord));
	}

	/**
	 * 保存记录
	 * @param userId
	 * @param transactionId
	 * @param amount
	 * @param tradeType
	 * @param status
	 * @param statusDesc
	 */
	@Override
	public void saveMohistRecord(Long userId, String transactionId, BigDecimal amount, Integer tradeType, String method, Integer status, String statusDesc) {
		MohistRecord mohistRecord = new MohistRecord();
		mohistRecord.setUserId(userId);
		mohistRecord.setTransactionId(transactionId);
		mohistRecord.setTradeType(tradeType);
		mohistRecord.setAmount(amount);
		mohistRecord.setMethod(method);
		mohistRecord.setStatus(status);
		mohistRecord.setStatusDesc(statusDesc);
		this.save(mohistRecord);
	}
}
