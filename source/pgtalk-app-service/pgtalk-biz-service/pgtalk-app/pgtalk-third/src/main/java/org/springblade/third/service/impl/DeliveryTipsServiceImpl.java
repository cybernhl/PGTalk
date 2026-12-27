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
import org.springblade.im.mapper.DeliveryTipsMapper;
import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.third.service.IDeliveryTipsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 外送小费 服务实现类
 *
 * @author BladeX
 * @since 2021-09-23
 */
@Service
public class DeliveryTipsServiceImpl extends ServiceImpl<DeliveryTipsMapper, DeliveryTips> implements IDeliveryTipsService {

	@Override
	public List<DeliveryTips> getDeliveryTipsRecord(Long userId, String platformOrderNo) {
		return this.lambdaQuery().eq(DeliveryTips::getUserId, userId).eq(DeliveryTips::getPlatformOrderNo, platformOrderNo).eq(DeliveryTips::getPayStatus, PayStatus.SUCCESS.getCode()).list();
	}

	@Override
	public boolean updateDeliveryTipsRecord(Long userId, String platformOrderNo, Integer payStatus) {
		return this.lambdaUpdate().eq(DeliveryTips::getUserId, userId).eq(DeliveryTips::getPlatformOrderNo, platformOrderNo).set(DeliveryTips::getPayStatus, payStatus).update();
	}
}
