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
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.model.dto.MoneyOperateDTO;
import org.springblade.im.model.dto.TransferDTO;
import org.springblade.im.finance.vo.WalletVO;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 *  服务类
 *
 * @author Tyd
 * @since 2020-03-18
 */
public interface IWalletService extends IService<Wallet> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wallet
	 * @return
	 */
	IPage<WalletVO> selectWalletPage(IPage<WalletVO> page, WalletVO wallet);

	/**
	 * 根據userid 查詢數據
	 * @param userId
	 * @return
	 */
	Wallet queryWalletByUserId(long userId);

    void initMoney(Long userId);

    BigDecimal getMoney(Long userId, WalletAccountEnum type);

    /**
	 * 更新钱包
	 * @param userId
	 * @param amount
	 * @param moneyDirect
	 * @return
	 */
	boolean updateWallet(long userId, BigDecimal amount, int moneyDirect);

	@Transactional(rollbackFor = Exception.class)
	boolean updateWallet(long userId, BigDecimal amount, int moneyDirect, WalletAccountEnum type);

	/**
	 * 详情
	 * @param wallet
	 * @return
	 */
	WalletVO detail(Wallet wallet);

	/**
	 * 统计持仓
	 * @return
	 */
	List<Wallet> statisticsHoldingCurrencyUser();

	/**
	 * 统计平台总点数
	 *
	 * @return
	 */
	BigDecimal sumPlatformTotal();

	/**
	 * 资金操作
	 *
	 * @param moneyOperateDTO
	 * @return
	 */
	R moneyOperate(MoneyOperateDTO moneyOperateDTO);

	/**
	 * 获取余额
	 *
	 * @param userId
	 * @return
	 */
	BigDecimal getMoney(Long userId);

	/**
	 * 转账
	 *
	 * @param transferDTO
	 * @return
	 */
	R transfer(TransferDTO transferDTO);

	Set<Long> countVoiceChatUserFunds(BigDecimal limit);
}
