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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.vo.CreditCardConsumerRecordVO;
import org.springblade.im.excel.CreditCardConsumerRecordExcelVo;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 信用卡消费记录 服务类
 *
 * @author BladeX
 * @since 2021-03-22
 */
public interface ICreditCardConsumerRecordService extends IService<CreditCardConsumerRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param creditCardConsumerRecord
	 * @return
	 */
	IPage<CreditCardConsumerRecordVO> selectCreditCardConsumerRecordPage(IPage<CreditCardConsumerRecordVO> page, Map<String, Object> creditCardConsumerRecord);

	R automaticGenerateSettlement(String date, String creditCardType, Integer day);

	@RedisLock("processCreditCardRefund")
	@Transactional(rollbackFor = Exception.class)
	R processCreditCardRefund(String creditCardType);

    List<CreditCardConsumerRecordExcelVo> exportCreditCardConsumerRecord(Map<String, Object> creditCardConsumerRecord);

	R activeRequestStatus(CreditCardConsumerRecord creditCardConsumerRecord);
}
