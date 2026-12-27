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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.user.entity.BusinessPayment;
import org.springblade.im.mapper.BusinessPaymentMapper;
import org.springblade.im.service.IBusinessPaymentService;
import org.springblade.im.user.vo.BusinessPaymentVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商家收款方式 服务实现类
 *
 * @author BladeX
 * @since 2020-05-19
 */
@Service
public class BusinessPaymentServiceImpl extends ServiceImpl<BusinessPaymentMapper, BusinessPayment> implements IBusinessPaymentService {

	@Override
	public IPage<BusinessPaymentVO> selectBusinessPaymentPage(IPage<BusinessPaymentVO> page, BusinessPaymentVO businessPayment) {
		return page.setRecords(baseMapper.selectBusinessPaymentPage(page, businessPayment));
	}

	@Override
	public List<BusinessPayment> getBusinessPaymentListByBusinessId(Long businessId) {
		return this.lambdaQuery().eq(BusinessPayment::getBusinessId, businessId).list();
	}

	@Override
	public BusinessPayment getBusinessPayment(Long userId, Integer type) {
		return this.lambdaQuery().eq(BusinessPayment::getUserId, userId).eq(BusinessPayment::getType, type).one();
	}
}

