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
import org.springblade.im.excel.LineRechargeRecordExcelVo;
import org.springblade.im.finance.dto.LinePayRefundDTO;
import org.springblade.im.finance.dto.LineRechargeRecordDTO;
import org.springblade.im.finance.entity.ElectronInvoice;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.vo.LineRechargeRecordVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * ATM充值記錄 服务类
 *
 * @author BladeX
 * @since 2020-04-12
 */
public interface ILineRechargeRecordService extends IService<LineRechargeRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param lineRechargeRecord
	 * @return
	 */
	IPage<LineRechargeRecordVO> selectLineRechargeRecordPage(IPage<LineRechargeRecordVO> page, LineRechargeRecordDTO lineRechargeRecord);

	/**
	 * 查詢詳情
	 * @param id
	 * @return
	 */
	LineRechargeRecordVO selectLineRechargeRecordDetail(Long id);

	/**
	 * 審核
	 * @param lineRechargeRecordVO
	 * @return
	 */
	R edit(LineRechargeRecordVO lineRechargeRecordVO);

	/**
	 * 導出
	 * @param lineRechargeRecord
	 * @return
	 */
	List<LineRechargeRecordExcelVo> getLineRechargeRecordExcelVo(LineRechargeRecordDTO lineRechargeRecord);

	/**
	 * 根据状态获取列表
	 * @param status
	 * @return
	 */
	List<LineRechargeRecord> getLineRechargeRecordList(Integer payStatus, Integer status);

	/**
	 * 统计汇款充值点数
	 *
	 * @param status
	 * @return
	 */
	BigDecimal sumRemitMoneyTotal(Integer status);

	/**
	 * 统计汇款充值赠送点数
	 *
	 * @param status
	 * @return
	 */
	BigDecimal sumRemitGiveMoneyTotal(Integer status);

	/**
	 * 银行订单查询
	 *
	 * @param id
	 * @return
	 */
	R bankOrderInquiry(Long id);

	/**
	 * 取消過期匯款訂單
	 * @return
	 */
	R cancelRemittanceOrder();

	/**
	 * 取消过期汇款订单
	 * @param remittanceType 汇款类型
	 * @param minute 分钟
	 * @return
	 */
    R cancelRemittanceOrder(String remittanceType, Integer minute);

    /**
	 * 马上生成发票
	 * @param id
	 * @return
	 */
	R liveCreateInvoice(Long id);

	/**
	 * 查詢電子發票數據
	 * @param invoiceId
	 * @return
	 */
	R queryInvoiceItem(Long invoiceId);

    R linePayRefund(LinePayRefundDTO linePayRefundDTO);

	/**
	 * 查詢昨天生成的發票記錄
	 * @param
	 * @return
	 */
	List<LineRechargeRecord> selectListByTime(long begTime, long endTime);


}
