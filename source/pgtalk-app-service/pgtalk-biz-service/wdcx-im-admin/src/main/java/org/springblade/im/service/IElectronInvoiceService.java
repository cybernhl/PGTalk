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
import org.springblade.im.finance.entity.ElectronInvoice;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.vo.ElectronInvoiceVO;
import org.springblade.common.model.vo.BusinessInvoiceInfo;

import java.math.BigDecimal;

/**
 * 電子發票信息記錄 服务类
 *
 * @author lgq
 * @since 2020-12-24
 */
public interface IElectronInvoiceService extends IService<ElectronInvoice> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param electronInvoice
	 * @return
	 */
	IPage<ElectronInvoiceVO> selectElectronInvoicePage(IPage<ElectronInvoiceVO> page, ElectronInvoiceVO electronInvoice);

	/**
	 * 創建發票
	 * @param userId 用戶id
	 * @param transactionId 充值id
	 * @param bizType 業務類型
	 * @param amount 金額
	 * @return
	 */
	R createInvoice(Long userId, String transactionId, Integer bizScene, Integer bizType, BigDecimal amount);

	/**
	 * 通过汇款对象生成数据
	 * @param lineRechargeRecord
	 * @return
	 */
	R liveCreateInvoiceByRechargeObj(LineRechargeRecord lineRechargeRecord);

	/**
	 * 通过汇款对象生成数据
	 * @param lineRechargeRecord
	 * @return
	 */
	R liveNoAsyncCreateInvoiceByRechargeObj(LineRechargeRecord lineRechargeRecord);


	/**
	 * 查詢電子發票數據
	 * @param id
	 * @return
	 */
	R queryInvoiceItem(Long id);


	/**
	 * 根據 rechargeId 查詢 發票數據
	 * @param rechargeId
	 * @return
	 */
	ElectronInvoice queryElectronInvoiceByRechargeId(Long rechargeId);

	ElectronInvoice queryElectronInvoiceByRechargeId(String rechargeId, Integer bizType);


	/**
	 *創建用戶昨天的消費記錄
	 * @param
	 * @return
	 */
	R createYesterdayInvoice(String date)throws Exception;

	R createCompanyInvoice(Long userId, String transactionId, Integer invoiceType, Integer bizScene, Integer bizType, BigDecimal amount, BusinessInvoiceInfo businessInvoiceInfo);
}
