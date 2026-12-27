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
import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RecommendActivity;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.activity.vo.RecommendActivityVO;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.RecommendActivityMapper;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * 推荐活动 服务实现类
 *
 * @author BladeX
 * @since 2020-10-21
 */
@Service
@AllArgsConstructor
public class RecommendActivityServiceImpl extends ServiceImpl<RecommendActivityMapper, RecommendActivity> implements IRecommendActivityService {

	private final IRechargeRecordService rechargeRecordService;

	@Override
	public IPage<RecommendActivityVO> selectRecommendActivityPage(IPage<RecommendActivityVO> page, RecommendActivity recommendActivity) {
		QueryWrapper<RecommendActivity> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNoneBlank(recommendActivity.getTitle()), "ra.title", recommendActivity.getTitle())
			.between(Func.isNotEmpty(recommendActivity.getStartTime()) && Func.isNotEmpty(recommendActivity.getEndTime()), "ra.create_time", recommendActivity.getStartTime(), recommendActivity.getEndTime())
			.lambda()
			.eq(Func.isNotEmpty(recommendActivity.getStatus()), RecommendActivity::getStatus, recommendActivity.getStatus())
			.eq(Func.isNotEmpty(recommendActivity.getRechargeLimit()), RecommendActivity::getRechargeLimit, recommendActivity.getRechargeLimit())
			.groupBy(RecommendActivity::getId)
			.orderByDesc(RecommendActivity::getCreateTime)
		;
		List<RecommendActivityVO> records = baseMapper.selectRecommendActivityPage(page, queryWrapper);
		List<RecommendActivityVO> list = new LinkedList<>();
		records.stream().forEach(item -> {
			BigDecimal rechargePgTotal = rechargeRecordService.sumRechargePgTotal(null, item.getStartTime().getTime(), item.getEndTime().getTime());
			item.setRechargeAmount(rechargePgTotal.stripTrailingZeros().toPlainString());
			list.add(item);
		});
		return page.setRecords(list);
	}
}
