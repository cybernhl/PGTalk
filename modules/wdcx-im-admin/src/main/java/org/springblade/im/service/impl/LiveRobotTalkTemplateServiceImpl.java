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

import org.springblade.im.live.entity.LiveRobotTalkTemplate;
import org.springblade.im.live.vo.LiveRobotTalkTemplateVO;
import org.springblade.im.mapper.LiveRobotTalkTemplateMapper;
import org.springblade.im.service.ILiveRobotTalkTemplateService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.LiveRobotTalkTemplateExcelVo;

import java.util.List;

/**
 * 直播機器人對話模板 服务实现类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Service
public class LiveRobotTalkTemplateServiceImpl extends ServiceImpl<LiveRobotTalkTemplateMapper, LiveRobotTalkTemplate> implements ILiveRobotTalkTemplateService {

	@Override
	public IPage<LiveRobotTalkTemplateVO> selectLiveRobotTalkTemplatePage(IPage<LiveRobotTalkTemplateVO> page, LiveRobotTalkTemplateVO liveRobotTalkTemplate) {
		return page.setRecords(baseMapper.selectLiveRobotTalkTemplatePage(page, liveRobotTalkTemplate));
	}

    @Override
    public List<LiveRobotTalkTemplateExcelVo> exportLiveRobotTalkTemplate(LiveRobotTalkTemplate liveRobotTalkTemplate) {
        return baseMapper.exportLiveRobotTalkTemplate(Condition.getQueryWrapper(liveRobotTalkTemplate));
    }

	@Override
	public boolean updateTalkTemplateContentRoleNum(Long templateId, Integer roleNum) {
		return this.lambdaUpdate().eq(LiveRobotTalkTemplate::getId, templateId).set(LiveRobotTalkTemplate::getRoleNum, roleNum).update();
	}
}
