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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.finance.entity.Transform;
import org.springblade.im.mapper.TransformMapper;
import org.springblade.im.service.ITransformService;
import org.springblade.im.finance.vo.TransformVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 转账记录 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Service
public class TransformServiceImpl extends ServiceImpl<TransformMapper, Transform> implements ITransformService {

	@Override
	public IPage<TransformVO> selectTransformPage(IPage<TransformVO> page, TransformVO transform) {
		return page.setRecords(baseMapper.selectTransformPage(page, transform));
	}

	@Override
	public BigDecimal sumReceiveUserTransferTotal(Long userId, Long startTime, Long endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<Transform>query().select("IFNULL(sum(amount),0) as total").lambda().eq(Transform::getDestId, userId).eq(Transform::getStatus, 2).between(Transform::getSendTime, startTime, endTime));
		return new BigDecimal(map.get("total").toString());
	}
}
