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
import org.springblade.im.finance.dto.WithdrawDTO;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.excel.WithdrawExcelVo;
import org.springblade.im.finance.vo.WithdrawVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 提现记录 服务类
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface IWithdrawService extends IService<Withdraw> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param withdraw
	 * @return
	 */
	IPage<WithdrawVO> selectWithdrawPage(IPage<WithdrawVO> page, WithdrawDTO withdraw, Long agentId);

	/**
	 * 详情
	 * @param id
	 * @return
	 */
	WithdrawVO detail(Long id);

	/**
	 * 導出
	 * @param withdraw
	 * @return
	 */
	List<WithdrawExcelVo> exportWithdraw(WithdrawDTO withdraw, Long agentId);

	/**
	 * 批量結賬
	 * @param ids
	 * @return
	 */
	R batchBillPlease(List<Long> ids);

	/**
	 * 根据状态获取列表
	 * @param status
	 * @return
	 */
	List<Withdraw> getWithdrawList(Integer status);

	/**
	 * 批量发起结帐
	 * @return
	 */
	R batchSquareAccounts(Integer checkoutPeriod);

	/**
	 * 更新结账
	 *
	 * @param withdraw
	 * @return
	 */
	R updateWithdraw(Withdraw withdraw);

	/**
	 * 跟新结账退还
	 * @param withdraw
	 * @return
	 */
	R updateWithdrawRefundAmount(Withdraw withdraw);

	/**
	 * 统计提现成功点数
	 *
	 * @param status
	 * @return
	 */
	BigDecimal sumWithdrawSuccessTotal(Integer status);

	/**
	 * 统计待审核提现点数
	 *
	 * @return
	 */
	BigDecimal sumWithdrawVerifyTotal();
}
