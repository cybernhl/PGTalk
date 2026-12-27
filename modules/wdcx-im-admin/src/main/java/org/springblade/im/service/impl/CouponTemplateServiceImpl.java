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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.dto.CouponTemplateDTO;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.vo.CouponTemplateVO;
import org.springblade.im.excel.CouponTemplateExcelVo;
import org.springblade.im.mapper.CouponTemplateMapper;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.ICouponTemplateService;
import org.springblade.im.user.entity.Business;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 優惠券模板 服务实现类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Service
public class CouponTemplateServiceImpl extends ServiceImpl<CouponTemplateMapper, CouponTemplate> implements ICouponTemplateService {

	@Autowired
	private IBusinessService businessService;

	@Override
	public IPage<CouponTemplateVO> selectCouponTemplatePage(IPage<CouponTemplateVO> page, CouponTemplateVO couponTemplate) {
		return page.setRecords(baseMapper.selectCouponTemplatePage(page, couponTemplate));
	}

    @Override
    public List<CouponTemplateExcelVo> exportCouponTemplate(CouponTemplate couponTemplate) {
        return baseMapper.exportCouponTemplate(Condition.getQueryWrapper(couponTemplate));
    }

	public R checkParticipant(String participant) {
		List<Long> userIds = Func.toLongList(participant);
		List<Long> list = businessService.lambdaQuery().in(Business::getUserId, userIds).eq(Business::getStatus, IsEnable.enabled.getCode()).list().stream().map(Business::getUserId).collect(Collectors.toList());
		if (list.size() == 0) {
			return R.fail(participant + "此用戶ID非商家或非正確的用戶ID");
		}
		List<Long> doesNotExist = userIds.stream().filter(item -> !list.contains(item)).distinct().collect(Collectors.toList());
		if (doesNotExist.size() > 0) {
			return R.fail(Func.join(doesNotExist) + "此用戶ID非商家或非正確的用戶ID");
		}
		return R.status(true);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R saveCouponTemplate(CouponTemplateDTO templateDTO) {
		if (templateDTO.getUseLimit() == 1){
			R checkParticipant = checkParticipant(templateDTO.getUseRule());
			if (!checkParticipant.isSuccess()){
				return checkParticipant;
			}
		}
		return R.status(this.save(templateDTO));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R handlingExpiredCouponTemplate() {
		LocalDateTime now = LocalDateTime.now();
		this.update(Wrappers.lambdaUpdate(CouponTemplate.class)
			.set(CouponTemplate::getStatus, 2).set(CouponTemplate::getUpdateTime, now)
			.eq(CouponTemplate::getStatus, 1)
			.eq(CouponTemplate::getPeriodType, 1)
			.apply("json_extract(expiration, '$.expiredTime') <= {0}", now)
		);
		return R.status(true);
	}
}
