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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.PopularizeSettlementRecord;
import org.springblade.im.mapper.PopularizeSettlementRecordMapper;
import org.springblade.activity.service.IPopularizeSettlementRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 推广结算记录 服务实现类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Service
public class PopularizeSettlementRecordServiceImpl extends ServiceImpl<PopularizeSettlementRecordMapper, PopularizeSettlementRecord> implements IPopularizeSettlementRecordService {

	@Override
	public Result<PgPage<PopularizeSettlementRecord>> getPopularizeSettlementRecordList(Long userId, PageDTO pageDTO) {
		IPage<PopularizeSettlementRecord> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return Result.data(PgPage.of(this.page(page, Wrappers.<PopularizeSettlementRecord>lambdaQuery()
			.eq(PopularizeSettlementRecord::getUserId, userId)
			.orderByDesc(PopularizeSettlementRecord::getCreateTime))));
	}

	@Override
	public BigDecimal getSettleMoney(Long userId) {
		QueryWrapper<PopularizeSettlementRecord> queryWrapper = new QueryWrapper<PopularizeSettlementRecord>();
		queryWrapper.eq("status", "2");
		queryWrapper.eq(userId != null, "user_id", userId);
		queryWrapper.select("IFNULL(sum(reward),0) as total ");
		Map<String, Object> map = getMap(queryWrapper);
		return new BigDecimal(String.valueOf(map.get("total")));
	}
}
