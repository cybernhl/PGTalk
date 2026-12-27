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
import org.springblade.core.tool.api.R;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.vo.CreditCardConsumerDetailRecordVO;
import org.springblade.im.excel.CreditCardConsumerDetailRecordExcelVo;

import java.util.List;

/**
 * 信用卡消费记录明细 服务类
 *
 * @author BladeX
 * @since 2021-09-06
 */
public interface ICreditCardConsumerDetailRecordService extends IService<CreditCardConsumerDetailRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param creditCardConsumerDetailRecord
	 * @return
	 */
	IPage<CreditCardConsumerDetailRecordVO> selectCreditCardConsumerDetailRecordPage(IPage<CreditCardConsumerDetailRecordVO> page, CreditCardConsumerDetailRecordVO creditCardConsumerDetailRecord);

    /**
     * 导出
     *
     * @param creditCardConsumerDetailRecord
     * @return
     */
    List<CreditCardConsumerDetailRecordExcelVo> exportCreditCardConsumerDetailRecord(CreditCardConsumerDetailRecord creditCardConsumerDetailRecord);

	String createSinopacTransactionInfo(String date, String creditCardType);

    R settlementRepair(String date, String creditCardType, String dateList, String tradeTypes);

    R settlement(String date, String creditCardType);
}
