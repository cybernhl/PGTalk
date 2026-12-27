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
package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.DeliveryRegulationMapper;
import org.springblade.im.third.entity.DeliveryRegulation;
import org.springblade.third.service.IDeliveryRegulationService;
import org.springframework.stereotype.Service;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2021-10-12
 */
@Service
public class DeliveryRegulationServiceImpl extends ServiceImpl<DeliveryRegulationMapper, DeliveryRegulation> implements IDeliveryRegulationService {

	@Override
	public boolean isAgree(Long userId) {
		return this.lambdaQuery().eq(DeliveryRegulation::getUserId, userId).last("Limit 1").count() > 0;
	}

	@Override
	public boolean saveRegulation(Long loginUserId) {
		DeliveryRegulation deliveryRegulation = new DeliveryRegulation();
		deliveryRegulation.setUserId(loginUserId);
		return save(deliveryRegulation);
	}
}
