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
package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.LiveRobotTalkTemplateContent;
import org.springblade.im.mapper.LiveRobotTalkTemplateContentMapper;
import org.springblade.live.service.ILiveRobotTalkTemplateContentService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播機器人對話模板內容 服务实现类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Service
public class LiveRobotTalkTemplateContentServiceImpl extends ServiceImpl<LiveRobotTalkTemplateContentMapper, LiveRobotTalkTemplateContent> implements ILiveRobotTalkTemplateContentService {

	@Override
	public List<LiveRobotTalkTemplateContent> getLiveRobotTalkTemplateContent(Long templateId) {
		return this.lambdaQuery().eq(LiveRobotTalkTemplateContent::getTemplateId, templateId).orderByAsc(LiveRobotTalkTemplateContent::getOrderNum).list();
	}

	@Override
	public List<String> getLiveRobotTalkTemplateContentRoleName(Long templateId) {
		return this.list(Wrappers.<LiveRobotTalkTemplateContent>query().select("DISTINCT role_name").lambda()
			.eq(LiveRobotTalkTemplateContent::getTemplateId, templateId)
			.orderByAsc(LiveRobotTalkTemplateContent::getOrderNum))
			.stream()
			.map(LiveRobotTalkTemplateContent::getRoleName)
			.collect(Collectors.toList());
	}
}
