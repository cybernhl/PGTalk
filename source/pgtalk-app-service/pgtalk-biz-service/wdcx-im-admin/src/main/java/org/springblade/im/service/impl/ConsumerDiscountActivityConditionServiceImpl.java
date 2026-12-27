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
import org.springblade.im.finance.entity.ConsumerDiscountActivityCondition;
import org.springblade.im.mapper.ConsumerDiscountActivityConditionMapper;
import org.springblade.im.service.IConsumerDiscountActivityConditionService;
import org.springblade.im.finance.vo.ConsumerDiscountActivityConditionVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消费优惠活动条件 服务实现类
 *
 * @author BladeX
 * @since 2020-12-09
 */
@Service
public class ConsumerDiscountActivityConditionServiceImpl extends ServiceImpl<ConsumerDiscountActivityConditionMapper, ConsumerDiscountActivityCondition> implements IConsumerDiscountActivityConditionService {

	@Override
	public IPage<ConsumerDiscountActivityConditionVO> selectConsumerDiscountActivityConditionPage(IPage<ConsumerDiscountActivityConditionVO> page, ConsumerDiscountActivityConditionVO complaintDiscountActivityCondition) {
		return page.setRecords(baseMapper.selectConsumerDiscountActivityConditionPage(page, complaintDiscountActivityCondition));
	}

	@Override
	public List<ConsumerDiscountActivityCondition> getListByActivityId(Long activity, Integer targetType) {
		return this.lambdaQuery().eq(ConsumerDiscountActivityCondition::getActivityId, activity).eq(ConsumerDiscountActivityCondition::getTargetType, targetType).list();
	}
}
