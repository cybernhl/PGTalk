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

import org.springblade.core.mp.support.Condition;
import org.springblade.im.live.entity.LiveKick;
import org.springblade.im.live.vo.LiveKickVO;
import org.springblade.im.mapper.LiveKickMapper;
import org.springblade.im.service.ILiveKickService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Map;

/**
 * 直播踢人 服务实现类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Service
public class LiveKickServiceImpl extends ServiceImpl<LiveKickMapper, LiveKick> implements ILiveKickService {

	@Override
	public IPage<LiveKickVO> selectLiveKickPage(IPage<LiveKickVO> page, Map<String, Object> liveKick) {
		return page.setRecords(baseMapper.selectLiveKickPage(page, Condition.getQueryWrapper(liveKick, LiveKick.class)));
	}

}
