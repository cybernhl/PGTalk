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
import org.apache.commons.lang.StringUtils;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.entity.ConcertRefundOrder;
import org.springblade.im.activity.vo.ConcertRefundOrderVO;
import org.springblade.im.mapper.ConcertRefundOrderMapper;
import org.springblade.im.service.IConcertRefundOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ConcertRefundOrderExcelVo;

import java.util.List;

/**
 * 演唱會退票記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Service
public class ConcertRefundOrderServiceImpl extends ServiceImpl<ConcertRefundOrderMapper, ConcertRefundOrder> implements IConcertRefundOrderService {

	@Override
	public IPage<ConcertRefundOrderVO> selectConcertRefundOrderPage(IPage<ConcertRefundOrderVO> page, ConcertRefundOrderVO concertRefundOrder) {
		return page.setRecords(baseMapper.selectConcertRefundOrderPage(page, getQueryWrapper(concertRefundOrder)));
	}

    @Override
    public List<ConcertRefundOrderExcelVo> exportConcertRefundOrder(ConcertRefundOrder concertRefundOrder) {
        return baseMapper.exportConcertRefundOrder(Condition.getQueryWrapper(concertRefundOrder));
    }

    private QueryWrapper<ConcertRefundOrderVO> getQueryWrapper(ConcertRefundOrderVO concertRefundOrder){
		return new QueryWrapper<ConcertRefundOrderVO>()
			.gt(StringUtils.isNotBlank(concertRefundOrder.getStartTime()), "cr.pay_time", concertRefundOrder.getStartTime())
			.lt(StringUtils.isNotBlank(concertRefundOrder.getEndTime()), "cr.pay_time", concertRefundOrder.getEndTime())
			.eq(concertRefundOrder.getUserId() != null, "cr.user_id", concertRefundOrder.getUserId())
			.orderByDesc("cr.create_time");
	}
}
