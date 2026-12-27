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
import org.springblade.im.live.entity.LiveClassify;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.im.mapper.LiveClassifyMapper;
import org.springblade.im.service.ILiveClassifyService;
import org.springblade.im.live.vo.LiveClassifyVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 直播分类 服务实现类
 *
 * @author BladeX
 * @since 2021-01-18
 */
@Service
public class LiveClassifyServiceImpl extends ServiceImpl<LiveClassifyMapper, LiveClassify> implements ILiveClassifyService {

	@Override
	public IPage<LiveClassifyVO> selectLiveClassifyPage(IPage<LiveClassifyVO> page, LiveClassifyVO liveClassify) {
		return page.setRecords(baseMapper.selectLiveClassifyPage(page, liveClassify));
	}

	@Override
	public Map<Long, String> getLiveClassifyMap() {
		List<LiveClassify> list = this.lambdaQuery().eq(LiveClassify::getStatus, YesNoEnum.是.getCode()).list();
		return list.stream().collect(Collectors.toMap(LiveClassify::getId, LiveClassify::getName));
	}

}
