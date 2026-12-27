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

import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.ConsumerRefundRecord;
import org.springblade.im.finance.vo.ConsumerRefundRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 消费退款记录 服务类
 *
 * @author BladeX
 * @since 2021-03-22
 */
public interface IConsumerRefundRecordService extends IService<ConsumerRefundRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param consumerRefundRecord
	 * @return
	 */
	IPage<ConsumerRefundRecordVO> selectConsumerRefundRecordPage(IPage<ConsumerRefundRecordVO> page, ConsumerRefundRecordVO consumerRefundRecord);

    R processRefund(ConsumerRefundRecord consumerRefundRecord);

    List<Map<String, Object>> getAgentBusinessUserConsumptionRefundList(List<Long> businessList, String startTime, String endTime);

	BigDecimal countAgentBusinessUserConsumption(List<Long> businessList, String startTime, String endTime);

	boolean updateWithdrawStatus(List<Long> businessList, String startTime, String endTime);

	boolean updateWithdrawStatus(Long business);
}
