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
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.ConsumerDiscountActivityDTO;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;
import org.springblade.im.finance.entity.ConsumerDiscountActivityCondition;
import org.springblade.im.mapper.ConsumerDiscountActivityMapper;
import org.springblade.im.service.IConsumerDiscountActivityConditionService;
import org.springblade.im.service.IConsumerDiscountActivityService;
import org.springblade.im.finance.vo.ConsumerDiscountActivityVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

import static org.springblade.core.cache.constant.CacheConstant.PARAM_CACHE;

/**
 * 消费优惠活动 服务实现类
 *
 * @author BladeX
 * @since 2020-12-09
 */
@Service
public class ConsumerDiscountActivityServiceImpl extends ServiceImpl<ConsumerDiscountActivityMapper, ConsumerDiscountActivity> implements IConsumerDiscountActivityService {

	@Autowired
	private IConsumerDiscountActivityConditionService complaintDiscountActivityConditionService;

	@Override
	public IPage<ConsumerDiscountActivityVO> selectConsumerDiscountActivityPage(IPage<ConsumerDiscountActivityVO> page, ConsumerDiscountActivityVO complaintDiscountActivity) {
		return page.setRecords(baseMapper.selectConsumerDiscountActivityPage(page, complaintDiscountActivity));
	}

	@Override
	public R<ConsumerDiscountActivityVO> detail(ConsumerDiscountActivity activity) {

		ConsumerDiscountActivity detail = this.getOne(Condition.getQueryWrapper(activity));

		if (Func.isEmpty(detail)) {
			return R.fail("活動不存在");
		}

		ConsumerDiscountActivityVO data = Objects.requireNonNull(BeanUtil.copy(detail, ConsumerDiscountActivityVO.class));

		List<ConsumerDiscountActivityCondition> recommendConditionList = complaintDiscountActivityConditionService.getListByActivityId(detail.getId(), 0);
		data.setRecommendConditionList(recommendConditionList);

		List<ConsumerDiscountActivityCondition> noRecommendConditionList = complaintDiscountActivityConditionService.getListByActivityId(detail.getId(), 1);
		data.setNoRecommendConditionList(noRecommendConditionList);

		return R.data(data);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submit(ConsumerDiscountActivityDTO activity) {
		boolean save = saveOrUpdate(activity);
		if (save) {
			Long activityId = activity.getId();
			List<ConsumerDiscountActivityCondition> recommendConditionList = activity.getRecommendConditionList();
			if (!recommendConditionList.isEmpty() && recommendConditionList.size() > 0) {
				recommendConditionList.stream().forEach(item -> {
					item.setActivityId(activityId);
					complaintDiscountActivityConditionService.saveOrUpdate(item);
				});
			}
			List<ConsumerDiscountActivityCondition> noRecommendConditionList = activity.getNoRecommendConditionList();
			if (!noRecommendConditionList.isEmpty() && noRecommendConditionList.size() > 0) {
				noRecommendConditionList.stream().forEach(item -> {
					item.setActivityId(activityId);
					complaintDiscountActivityConditionService.saveOrUpdate(item);
				});
			}
		}
		return R.status(save);
	}

	@Override
	public R consumerDiscountActivityEnableList() {
		return R.data(baseMapper.selectConsumerActivityEnable());
	}

	@Override
	public R updateConsumerDiscountActivityEnable(String key, String value) {
		baseMapper.updateConsumerActivityEnable(key, value);
		CacheUtil.clear(PARAM_CACHE);
		CacheUtil.clear(PARAM_CACHE, Boolean.FALSE);
		return R.success("成功");
	}
}
