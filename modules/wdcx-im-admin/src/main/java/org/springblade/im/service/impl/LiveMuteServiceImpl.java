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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.live.entity.LiveMute;
import org.springblade.im.live.feign.ILiveClient;
import org.springblade.im.live.vo.LiveMuteVO;
import org.springblade.im.mapper.LiveMuteMapper;
import org.springblade.im.service.ILiveMuteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;
import java.util.Map;

/**
 * 直播禁言 服务实现类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Service
public class LiveMuteServiceImpl extends ServiceImpl<LiveMuteMapper, LiveMute> implements ILiveMuteService {

	@Autowired
	private ILiveClient liveClient;

	@Override
	public IPage<LiveMuteVO> selectLiveMutePage(IPage<LiveMuteVO> page, Map<String, Object> liveMute) {
		return page.setRecords(baseMapper.selectLiveMutePage(page, Condition.getQueryWrapper(liveMute, LiveMute.class)));
	}

	@Override
	public boolean removeLiveMuteByIds(String ids) {
		List<Long> idList = Func.toLongList(ids);
		List<LiveMute> liveMutes = lambdaQuery().in(LiveMute::getId, idList).list();
		for (LiveMute liveMute : liveMutes) {
			liveClient.sendLiveAuditNotice(liveMute.getUserId(), 1, "", IMConstants.MSG_TYPE_LIVE_MUTE);
		}
		return removeByIds(idList);
	}
}
