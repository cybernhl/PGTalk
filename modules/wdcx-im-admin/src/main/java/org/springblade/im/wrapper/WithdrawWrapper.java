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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.ExtendData;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.finance.vo.WithdrawVO;
import org.springblade.system.cache.DictCache;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 提现记录包装类,返回视图层所需的字段
 *
 * @author Tyd
 * @since 2020-03-16
 */
public class WithdrawWrapper extends BaseEntityWrapper<Withdraw, WithdrawVO>  {

	public static WithdrawWrapper build() {
		return new WithdrawWrapper();
 	}

	@Override
	public WithdrawVO entityVO(Withdraw withdraw) {
		WithdrawVO withdrawVO = Objects.requireNonNull(BeanUtil.copy(withdraw, WithdrawVO.class));

		Integer payType = withdrawVO.getPayType();
		if (Func.isNotEmpty(payType)) {
			withdrawVO.setTypeStr(DictCache.getValue("withdraw_pay_type", payType));
		}
		Integer status = withdrawVO.getStatus();
		if (Func.isNotEmpty(status)) {
			withdrawVO.setStatusStr(DictCache.getValue("withdraw_status", status));
		}
		if (Func.isEmpty(withdrawVO.getMoney())) {
			withdrawVO.setMoney(BigDecimal.ZERO);
		}
		return withdrawVO;
	}

	public WithdrawVO entityVOv2(WithdrawVO withdrawVO) {
		Integer payType = withdrawVO.getPayType();
		if (Func.isNotEmpty(payType)) {
			withdrawVO.setTypeStr(DictCache.getValue("withdraw_pay_type", payType));
		}
		Integer status = withdrawVO.getStatus();
		if (Func.isNotEmpty(status)) {
			withdrawVO.setStatusStr(DictCache.getValue("withdraw_status", status));
		}
		String extendDataStr = withdrawVO.getExtendDataStr();
		if (Func.isNotBlank(extendDataStr)) {
			withdrawVO.setExtendData(JSONObject.parseObject(extendDataStr, ExtendData.class));
			withdrawVO.setExtendDataStr(null);
		}
		if (Func.isEmpty(withdrawVO.getMoney())) {
			withdrawVO.setMoney(BigDecimal.ZERO);
		}
		return withdrawVO;
	}

	public List<WithdrawVO> listVOv2(List<WithdrawVO> list) {
		return (List)list.stream().map(this::entityVOv2).collect(Collectors.toList());
	}

	public IPage<WithdrawVO> pageVOv2(IPage<WithdrawVO> pages) {
		List<WithdrawVO> records = listVOv2(pages.getRecords());
		IPage<WithdrawVO> pageVo = new Page(pages.getCurrent(), pages.getSize(), pages.getTotal());
		pageVo.setRecords(records);
		return pageVo;
	}

}
