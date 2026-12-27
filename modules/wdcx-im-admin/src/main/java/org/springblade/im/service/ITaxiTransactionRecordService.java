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
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.finance.vo.TaxiTransactionRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.Map;

/**
 * 的士交易记录 服务类
 *
 * @author BladeX
 * @since 2021-02-02
 */
public interface ITaxiTransactionRecordService extends IService<TaxiTransactionRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param taxiTransactionRecord
	 * @return
	 */
	IPage<TaxiTransactionRecordVO> selectTaxiTransactionRecordPage(IPage<TaxiTransactionRecordVO> page, TaxiTransactionRecordVO taxiTransactionRecord);

	String createTransactionInfo(Map<String, Object> taxiTransactionRecord);

	R settlement(Map<String, Object> taxiTransactionRecord);

	R callback(TaxiTransactionRecord taxiTransactionRecord);

	List<TaxiTransactionRecord> getTaxiTransactionRecordByCallbackStatus(Integer callbackStatus);

    R cancelExpiredOrders(Integer hours);
}
