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

import org.springblade.im.excel.ConsumerTransferReportExcelVO;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.finance.vo.ConsumerTransferReportVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 消费转账记录 服务类
 *
 * @author BladeX
 * @since 2021-03-22
 */
public interface IConsumerTransferRecordService extends IService<ConsumerTransferRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param consumerTransferRecord
	 * @return
	 */
	IPage<ConsumerTransferRecordVO> selectConsumerTransferRecordPage(IPage<ConsumerTransferRecordVO> page, ConsumerTransferRecordVO consumerTransferRecord);

	/**
	 * 商家營業額報表分页
	 * @param page
	 * @param consumerTransferReport
	 * @return
	 */
	IPage<ConsumerTransferReportVO> selectConsumerTransferReportPage(IPage<ConsumerTransferReportVO> page, ConsumerTransferReportVO consumerTransferReport);

	/**
	 * 导出商家營業額報表
	 * @param consumerTransferReport
	 * @return
	 */
	List<ConsumerTransferReportExcelVO> exportConsumerTransferReport(ConsumerTransferReportVO consumerTransferReport);

	/**
	 * 代理商商家转账记录
	 * @param businessList
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	BigDecimal countAgentBusinessUserConsumption(List<Long> businessList, String startTime, String endTime);

	boolean updateWithdrawStatus(List<Long> businessList, String startTime, String endTime);

	boolean updateWithdrawStatus(Long business);

	List<Map<String, Object>> getAgentBusinessUserConsumptionList(List<Long> businessList, String startTime, String endTime);
}
