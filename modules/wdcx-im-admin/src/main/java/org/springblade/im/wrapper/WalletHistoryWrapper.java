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
package org.springblade.im.wrapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.WalletHistory;
import org.springblade.im.finance.vo.WalletHistoryVO;
import org.springblade.system.cache.DictCache;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 包装类,返回视图层所需的字段
 *
 * @author Tyd
 * @since 2020-03-16
 */
public class WalletHistoryWrapper extends BaseEntityWrapper<WalletHistory, WalletHistoryVO>  {

	public static WalletHistoryWrapper build() {
		return new WalletHistoryWrapper();
 	}

	@Override
	public WalletHistoryVO entityVO(WalletHistory walletHistory) {
		WalletHistoryVO walletHistoryVO = Objects.requireNonNull(BeanUtil.copy(walletHistory, WalletHistoryVO.class));

		return walletHistoryVO;
	}

	public WalletHistoryVO entityVOv2(WalletHistoryVO walletHistory) {
		Integer destType = walletHistory.getDestType();
		if (Func.isNotEmpty(destType)) {
			walletHistory.setDestTypeStr(DictCache.getValue("transaction_source", destType));
		}
		Integer moneyType = walletHistory.getMoneyType();
		if (Func.isNotEmpty(moneyType)) {
			walletHistory.setMoneyTypeStr(DictCache.getValue("transaction_type", moneyType));
		}
		return walletHistory;
	}

	public List<WalletHistoryVO> listVOv2(List<WalletHistoryVO> list) {
		return (List)list.stream().map(this::entityVOv2).collect(Collectors.toList());
	}

	public IPage<WalletHistoryVO> pageVOv2(IPage<WalletHistoryVO> pages) {
		List<WalletHistoryVO> records = listVOv2(pages.getRecords());
		IPage<WalletHistoryVO> pageVo = new Page(pages.getCurrent(), pages.getSize(), pages.getTotal());
		pageVo.setRecords(records);
		return pageVo;
	}
}
