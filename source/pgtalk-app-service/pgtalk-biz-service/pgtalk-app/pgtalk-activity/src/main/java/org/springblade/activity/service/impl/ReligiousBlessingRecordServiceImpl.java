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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.model.vo.ReligiousBlessingRecordDetailVO;
import org.springblade.activity.model.vo.ReligiousBlessingRecordListVO;
import org.springblade.activity.service.IReligiousBlessingConfigService;
import org.springblade.activity.service.IReligiousBlessingRecordService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.entity.ReligiousBlessingRecord;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.ReligiousBlessingRecordMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宗教祈福記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Service
public class ReligiousBlessingRecordServiceImpl extends ServiceImpl<ReligiousBlessingRecordMapper, ReligiousBlessingRecord> implements IReligiousBlessingRecordService {

	@Autowired
	private IReligiousBlessingConfigService religiousBlessingConfigService;

	@Override
	public boolean isExistReligiousBlessingRecord(Long userId, Long templeId) {
		return this.lambdaQuery().eq(ReligiousBlessingRecord::getUserId, userId).eq(Func.isNotEmpty(templeId), ReligiousBlessingRecord::getTempleId, templeId).eq(ReligiousBlessingRecord::getPayStatus, PayStatus.SUCCESS.getCode()).last("Limit 1").count() > 0;
	}

	@Override
	public PgPage<ReligiousBlessingRecordListVO> getReligiousBlessingRecordList(Long userId, Long templeId, PageDTO pageDTO) {
		IPage<ReligiousBlessingRecord> recordPage = this.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()), Wrappers.<ReligiousBlessingRecord>lambdaQuery()
			.eq(ReligiousBlessingRecord::getUserId, userId)
			.eq(Func.isNotEmpty(templeId), ReligiousBlessingRecord::getTempleId, templeId)
			.eq(ReligiousBlessingRecord::getPayStatus, PayStatus.SUCCESS.getCode())
			.orderByDesc(ReligiousBlessingRecord::getCreateTime)
		);
		List<ReligiousBlessingRecordListVO> listVOS = recordPage.getRecords()
			.parallelStream().map(item -> {
			ReligiousBlessingRecordListVO religiousBlessingRecordListVO = new ReligiousBlessingRecordListVO();
			religiousBlessingRecordListVO.setRecordId(item.getId());
			religiousBlessingRecordListVO.setLightName(item.getLightName());
			religiousBlessingRecordListVO.setBlessingName(item.getBlessingName());
			religiousBlessingRecordListVO.setCreateTime(item.getCreateTime());
			return religiousBlessingRecordListVO;
		}).collect(Collectors.toList());
		IPage<ReligiousBlessingRecordListVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(listVOS));
	}

	@Override
	public boolean updateBlessingRecordPayStatus(Long userId, String orderNo, Integer payStatus) {
		return this.lambdaUpdate()
			.eq(Func.isNotEmpty(userId), ReligiousBlessingRecord::getUserId, userId)
			.eq(ReligiousBlessingRecord::getOrderNo, orderNo)
			.set(ReligiousBlessingRecord::getUpdateTime, LocalDateTime.now())
			.set(ReligiousBlessingRecord::getPayStatus, payStatus).update();
	}

	@Override
	public Result<ReligiousBlessingRecordDetailVO> detail(Long userId, Long recordId) {
		ReligiousBlessingRecord record = this.lambdaQuery().eq(ReligiousBlessingRecord::getUserId, userId).eq(ReligiousBlessingRecord::getId, recordId).one();
		if (Func.isEmpty(record)) {
			return Result.createFail(TipConstant.ERROR);
		}
		ReligiousBlessingRecordDetailVO religiousBlessingRecordDetailVO = new ReligiousBlessingRecordDetailVO();
		BeanUtil.copy(record, religiousBlessingRecordDetailVO);
		LocalDateTime hideTime = record.getCreateTime().plusDays(7L);
		if (LocalDateTime.now().isBefore(hideTime)) {
			ReligiousBlessingConfig config = religiousBlessingConfigService.getById(record.getTempleId());
			if (Func.isNotEmpty(config)) {
				religiousBlessingRecordDetailVO.setProcessingImg(config.getProcessingImg());
			}
		}
		return Result.data(religiousBlessingRecordDetailVO);
	}

}
