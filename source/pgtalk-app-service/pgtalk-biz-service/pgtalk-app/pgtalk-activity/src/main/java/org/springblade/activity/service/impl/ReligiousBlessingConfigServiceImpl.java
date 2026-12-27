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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.model.vo.ReligiousMainVO;
import org.springblade.activity.service.IReligiousBlessingConfigService;
import org.springblade.activity.service.IReligiousBlessingRecordService;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.mapper.ReligiousBlessingConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 宗教祈福配置 服务实现类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Service
public class ReligiousBlessingConfigServiceImpl extends ServiceImpl<ReligiousBlessingConfigMapper, ReligiousBlessingConfig> implements IReligiousBlessingConfigService {

	@Autowired
	private IReligiousBlessingRecordService religiousBlessingRecordService;

	@Override
	public ReligiousBlessingConfig getReligiousBlessingConfig(Long templeId) {
		return this.lambdaQuery().eq(Func.isNotEmpty(templeId), ReligiousBlessingConfig::getId, templeId).eq(ReligiousBlessingConfig::getStatus, IsEnable.enabled.getCode()).last("Limit 1").one();
	}

	@Override
	public List<ReligiousBlessingConfig> getTempleList() {
	 	return this.lambdaQuery().eq(ReligiousBlessingConfig::getStatus, IsEnable.enabled.getCode()).list();
	}

	@Override
	public ReligiousMainVO getMain(Long userId, Long templeId) {
		ReligiousMainVO religiousMainVO = new ReligiousMainVO();
		religiousMainVO.setEnableReligiousBlessing(true);
		ReligiousBlessingConfig religiousBlessingConfig = getReligiousBlessingConfig(templeId);
		if (Func.isEmpty(religiousBlessingConfig)) {
			return religiousMainVO.setEnableReligiousBlessing(false);
		}
		religiousMainVO.setProtocol(religiousBlessingConfig.getProtocol());
		religiousMainVO.setFrontBanner(religiousBlessingConfig.getFrontBanner());
		religiousMainVO.setTempleId(religiousBlessingConfig.getId());
		religiousMainVO.setPrice(religiousBlessingConfig.getPrice());
		boolean existReligiousBlessingRecord = religiousBlessingRecordService.isExistReligiousBlessingRecord(userId, templeId);
		if (existReligiousBlessingRecord) {
			return religiousMainVO.setNotExpiredLightUp(true).setFrontMainImg(religiousBlessingConfig.getFrontLightUpImg());
		}
		return religiousMainVO.setNotExpiredLightUp(false).setFrontMainImg(religiousBlessingConfig.getFrontMainImg());
	}

}
