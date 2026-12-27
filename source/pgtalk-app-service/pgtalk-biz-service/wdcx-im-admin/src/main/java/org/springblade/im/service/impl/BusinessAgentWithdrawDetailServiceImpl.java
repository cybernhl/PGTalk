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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.BusinessAgentWithdrawDetailExcelVo;
import org.springblade.im.excel.UnitBusinessAgentWithdrawExcelVo;
import org.springblade.im.finance.entity.BusinessAgentWithdrawDetail;
import org.springblade.im.finance.vo.BusinessAgentWithdrawDetailVO;
import org.springblade.im.mapper.BusinessAgentWithdrawDetailMapper;
import org.springblade.im.service.IBusinessAgentWithdrawDetailService;
import org.springblade.im.user.dto.UnitBusinessAgentWithdrawDTO;
import org.springblade.im.user.vo.UnitBusinessAgentWithdrawVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商家代理商结算报表明细 服务实现类
 *
 * @author BladeX
 * @since 2021-08-26
 */
@Service
public class BusinessAgentWithdrawDetailServiceImpl extends ServiceImpl<BusinessAgentWithdrawDetailMapper, BusinessAgentWithdrawDetail> implements IBusinessAgentWithdrawDetailService {

	@Override
	public IPage<BusinessAgentWithdrawDetailVO> selectBusinessAgentWithdrawDetailPage(IPage<BusinessAgentWithdrawDetailVO> page, BusinessAgentWithdrawDetailVO businessAgentWithdrawDetail) {
		return page.setRecords(baseMapper.selectBusinessAgentWithdrawDetailPage(page, businessAgentWithdrawDetail));
	}

	@Override
	public List<BusinessAgentWithdrawDetailExcelVo> exportBusinessAgentWithdrawDetail(BusinessAgentWithdrawDetailVO businessAgentWithdrawDetail) {
		return baseMapper.exportBusinessAgentWithdrawDetail(Condition.getQueryWrapper(businessAgentWithdrawDetail));
	}

	@Override
	public IPage<UnitBusinessAgentWithdrawVO> selectBusinessWithdrawDetailList(IPage<UnitBusinessAgentWithdrawVO> page, UnitBusinessAgentWithdrawDTO withdraw) {
		Long agentId = AuthUtil.getUserId();
		return page.setRecords(baseMapper.selectBusinessWithdrawDetailList(page, getQw(agentId,withdraw)));
	}

	@Override
	public List<UnitBusinessAgentWithdrawExcelVo> exportBusinessAgentWithdraw(UnitBusinessAgentWithdrawDTO withdrawDTO) {
		Long agentId = AuthUtil.getUserId();
		List<UnitBusinessAgentWithdrawExcelVo> list = baseMapper.exportBusinessWithdrawDetailList(getQw(agentId,withdrawDTO));
		list.forEach(vo -> {
			if (vo.getCheckoutPeriod().equals("1")) {
				vo.setCheckoutPeriod("每週");
			} else if (vo.getCheckoutPeriod().equals("2")) {
				vo.setCheckoutPeriod("每半月");
			} else if (vo.getCheckoutPeriod().equals("3")) {
				vo.setCheckoutPeriod("每月");
			}
			if (vo.getPayType().equals("0")) {
				vo.setPayType("轉到PGP");
			} else if (vo.getPayType().equals("1")) {
				vo.setPayType("轉到銀行卡");
			}
		});
		return list;
	}

	@Override
	public UnitBusinessAgentWithdrawVO selectDetail(Long id) {
		Long agentId = AuthUtil.getUserId();
		UnitBusinessAgentWithdrawDTO withdraw = new UnitBusinessAgentWithdrawDTO();
		withdraw.setId(id);
		List<UnitBusinessAgentWithdrawVO> list = baseMapper.selectBusinessWithdrawDetailList(null, getQw(agentId,withdraw));
		return list.get(0);
	}

	private QueryWrapper<UnitBusinessAgentWithdrawDTO> getQw (Long agentId,UnitBusinessAgentWithdrawDTO withdraw) {
		return new QueryWrapper<UnitBusinessAgentWithdrawDTO>()
			.eq("w.user_id", agentId)
			.eq(Func.isNotEmpty(withdraw.getCheckoutMode()),"w.checkout_mode", withdraw.getCheckoutMode())
			.eq(Func.isNotEmpty(withdraw.getUserId()), "d.user_id", withdraw.getUserId())
			.eq(Func.isNotEmpty(withdraw.getCheckoutPeriod()), "w.checkout_period", withdraw.getCheckoutPeriod())
			.eq(Func.isNotEmpty(withdraw.getId()), "w.id", withdraw.getId())
			.between(Func.isNotEmpty(withdraw.getStartTime()) && Func.isNotEmpty(withdraw.getEndTime()),
				"w.create_time", withdraw.getStartTime(), withdraw.getEndTime())
			.orderByDesc("w.create_time")
		;
	}
}
