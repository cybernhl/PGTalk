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

import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.vo.DeliveryOrderVO;
import org.springblade.im.mapper.DeliveryOrderMapper;
import org.springblade.im.service.IDeliveryOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.DeliveryOrderExcelVo;

import java.util.List;

/**
 * 外送订单 服务实现类
 *
 * @author BladeX
 * @since 2021-09-17
 */
@Service
public class DeliveryOrderServiceImpl extends ServiceImpl<DeliveryOrderMapper, DeliveryOrder> implements IDeliveryOrderService {

	@Override
	public IPage<DeliveryOrderVO> selectDeliveryOrderPage(IPage<DeliveryOrderVO> page, DeliveryOrderVO deliveryOrder) {
		return page.setRecords(baseMapper.selectDeliveryOrderPage(page, deliveryOrder));
	}

    @Override
    public List<DeliveryOrderExcelVo> exportDeliveryOrder(DeliveryOrder deliveryOrder) {
        return baseMapper.exportDeliveryOrder(Condition.getQueryWrapper(deliveryOrder));
    }

	@Override
	public DeliveryOrder getDeliveryOrder(Long userId, String platformOrderNo) {
		return this.lambdaQuery()
			.eq(DeliveryOrder::getUserId, userId)
			.eq(DeliveryOrder::getPlatformOrderNo, platformOrderNo)
			.eq(DeliveryOrder::getPayStatus, PayStatus.SUCCESS.getCode())
			.orderByDesc(DeliveryOrder::getId)
			.last("Limit 1")
			.one();
	}
}
