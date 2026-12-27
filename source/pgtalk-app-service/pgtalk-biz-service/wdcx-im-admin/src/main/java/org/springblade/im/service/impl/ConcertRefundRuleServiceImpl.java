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

import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertRefundRuleDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertRefundRule;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertRefundRuleVO;
import org.springblade.im.mapper.ConcertRefundRuleMapper;
import org.springblade.im.model.dto.ConcertRefundDTO;
import org.springblade.im.service.IConcertActivityService;
import org.springblade.im.service.IConcertRefundRuleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ConcertRefundRuleExcelVo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 演唱會退票規則 服务实现类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Service
public class ConcertRefundRuleServiceImpl extends ServiceImpl<ConcertRefundRuleMapper, ConcertRefundRule> implements IConcertRefundRuleService {

	@Autowired
	private IConcertActivityService concertActivityService;
	@Override
	public IPage<ConcertRefundRuleVO> selectConcertRefundRulePage(IPage<ConcertRefundRuleVO> page, ConcertRefundRuleVO concertRefundRule) {
		return page.setRecords(baseMapper.selectConcertRefundRulePage(page, concertRefundRule));
	}

    @Override
    public List<ConcertRefundRuleExcelVo> exportConcertRefundRule(ConcertRefundRule concertRefundRule) {
        return baseMapper.exportConcertRefundRule(Condition.getQueryWrapper(concertRefundRule));
    }

	@Override
	public boolean saveConcertRefundRule(ConcertRefundDTO concertRefundDTO) {
		List<ConcertRefundRule> list = concertRefundDTO.getConcertRefundRuleList();
		List<ConcertRefundRule> ConcertRefundRuleList = new ArrayList<>();
		for (ConcertRefundRule concertRefundRule : list) {
			ConcertRefundRule refundRule = new ConcertRefundRule();
			refundRule.setActivityId(concertRefundRule.getActivityId());
			refundRule.setHandlingFee(concertRefundRule.getHandlingFee());
			refundRule.setBeginDay(concertRefundRule.getBeginDay());
			refundRule.setEndDay(concertRefundRule.getEndDay());
			refundRule.setIfRefund(concertRefundRule.getIfRefund());
			refundRule.setFeeType(concertRefundRule.getFeeType());
			refundRule.setIsDeleted(concertRefundRule.getIsDeleted());
			refundRule.setCreateTime(LocalDateTime.now());
			refundRule.setUpdateTime(LocalDateTime.now());
			refundRule.setOperator(AuthUtil.getUserName());
			ConcertRefundRuleList.add(refundRule);
		}
		concertActivityService.setConcertRefundRule(concertRefundDTO.getActivityId(),concertRefundDTO.getRefundDesc());
		return this.saveBatch(ConcertRefundRuleList);
	}

	@Override
	public boolean updateConcertRefundRule(ConcertRefundDTO concertRefundDTO) {
		List<ConcertRefundRule> list = concertRefundDTO.getConcertRefundRuleList();
		concertActivityService.setConcertRefundRule(concertRefundDTO.getActivityId(),concertRefundDTO.getRefundDesc());
		if (Func.isNotEmpty(list)){
			//獲取數據
			List<ConcertRefundRule> ruleList = this.lambdaQuery().eq(ConcertRefundRule::getActivityId, concertRefundDTO.getActivityId()).eq(ConcertRefundRule::getIsDeleted,0).list();
			List<ConcertRefundRule> ConcertRefundRuleList = new ArrayList<>();
			//遍歷傳輸的
			for (ConcertRefundRule concertRefundRule : list) {
				if (concertRefundRule.getId() == null){
					ConcertRefundRule refundRule = new ConcertRefundRule();
					refundRule.setActivityId(concertRefundRule.getActivityId());
					refundRule.setHandlingFee(concertRefundRule.getHandlingFee());
					refundRule.setBeginDay(concertRefundRule.getBeginDay());
					refundRule.setEndDay(concertRefundRule.getEndDay());
					refundRule.setIfRefund(concertRefundRule.getIfRefund());
					refundRule.setFeeType(concertRefundRule.getFeeType());
					refundRule.setIsDeleted(concertRefundRule.getIsDeleted());
					refundRule.setCreateTime(LocalDateTime.now());
					refundRule.setUpdateTime(LocalDateTime.now());
					refundRule.setOperator(AuthUtil.getUserName());
					ConcertRefundRuleList.add(refundRule);
				}
			}
			//跟數據庫對比
			for (ConcertRefundRule concertRefundRule : ruleList) {
				for (ConcertRefundRule refundRule : list) {
					if (refundRule.getId() != null && refundRule.getId().longValue() == concertRefundRule.getId()){
						//更新
						concertRefundRule.setActivityId(refundRule.getActivityId());
						concertRefundRule.setHandlingFee(refundRule.getHandlingFee());
						concertRefundRule.setFeeType(refundRule.getFeeType());
						concertRefundRule.setBeginDay(refundRule.getBeginDay());
						concertRefundRule.setEndDay(refundRule.getEndDay());
						concertRefundRule.setIfRefund(refundRule.getIfRefund());
						concertRefundRule.setIsDeleted(refundRule.getIsDeleted());
						concertRefundRule.setUpdateTime(LocalDateTime.now());
						concertRefundRule.setOperator(AuthUtil.getUserName());
						ConcertRefundRuleList.add(concertRefundRule);
						break;
					}
				}
			}

			this.saveOrUpdateBatch(ConcertRefundRuleList);
		}
			return true;
	}

	@Override
	public boolean submitConcertTicket(ConcertRefundDTO concertRefundDTO) {
		if (concertRefundDTO == null){
			return false;
		}
		List<ConcertRefundRule> ruleList = this.lambdaQuery().eq(ConcertRefundRule::getActivityId, concertRefundDTO.getActivityId()).eq(ConcertRefundRule::getIsDeleted,0).list();
		if (ruleList.size()>0){
			return updateConcertRefundRule(concertRefundDTO);
		}else {
			return saveConcertRefundRule(concertRefundDTO);
		}
	}

	@Override
	public ConcertRefundDTO detailConcertRefundRule(Long activityId) {
		List<ConcertRefundRule> list = this.lambdaQuery().eq(ConcertRefundRule::getActivityId, activityId).eq(ConcertRefundRule::getIsDeleted,0).list();
		ConcertActivity concertActivity = concertActivityService.selectConcertActivityById(activityId);
		ConcertRefundDTO concertRefundDTO = new ConcertRefundDTO();
		concertRefundDTO.setConcertRefundRuleList(list);
		concertRefundDTO.setRefundDesc(concertActivity.getRefundDesc());
		concertRefundDTO.setActivityId(activityId);
		return concertRefundDTO;
	}
}
