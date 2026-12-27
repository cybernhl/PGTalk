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
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.LiveRobotTalkTemplateContentExcelVo;
import org.springblade.im.live.dto.LiveRobotTalkTemplateContentDTO;
import org.springblade.im.live.entity.LiveRobotTalkTemplateContent;
import org.springblade.im.live.vo.LiveRobotTalkTemplateContentVO;
import org.springblade.im.mapper.LiveRobotTalkTemplateContentMapper;
import org.springblade.im.model.excel.RobotTalkTemplateContentExcelVo;
import org.springblade.im.service.ILiveRobotTalkTemplateContentService;
import org.springblade.im.service.ILiveRobotTalkTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 直播機器人對話模板內容 服务实现类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Service
public class LiveRobotTalkTemplateContentServiceImpl extends ServiceImpl<LiveRobotTalkTemplateContentMapper, LiveRobotTalkTemplateContent> implements ILiveRobotTalkTemplateContentService {

	@Autowired
	private ILiveRobotTalkTemplateService liveRobotTalkTemplateService;

	@Override
	public IPage<LiveRobotTalkTemplateContentVO> selectLiveRobotTalkTemplateContentPage(IPage<LiveRobotTalkTemplateContentVO> page, LiveRobotTalkTemplateContentVO liveRobotTalkTemplateContent) {
		return page.setRecords(baseMapper.selectLiveRobotTalkTemplateContentPage(page, liveRobotTalkTemplateContent));
	}

    @Override
    public List<LiveRobotTalkTemplateContentExcelVo> exportLiveRobotTalkTemplateContent(LiveRobotTalkTemplateContent liveRobotTalkTemplateContent) {
        return baseMapper.exportLiveRobotTalkTemplateContent(Condition.getQueryWrapper(liveRobotTalkTemplateContent));
    }

	private LiveRobotTalkTemplateContent getLastTalkTemplateContent(Long templateId) {
		return this.lambdaQuery().eq(LiveRobotTalkTemplateContent::getTemplateId, templateId).orderByDesc(LiveRobotTalkTemplateContent::getOrderNum).last("Limit 1").one();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "LiveRobotTalkTemplateContentChangeLock:", param = "#dto.templateId")
	public boolean insertTalkTemplateContent(LiveRobotTalkTemplateContentDTO dto) {
		Long contentId = dto.getContentId();
		Long templateId = dto.getTemplateId();
		LiveRobotTalkTemplateContent currentTemplateContent;
		if (Func.isEmpty(contentId)) {
			currentTemplateContent = getLastTalkTemplateContent(templateId);
		} else {
			// 當前模板內容
			currentTemplateContent = this.getById(contentId);
		}
		Integer orderNum = 0;
		if (Func.isNotEmpty(currentTemplateContent)) {
			orderNum = currentTemplateContent.getOrderNum();
		}
		LiveRobotTalkTemplateContent liveRobotTalkTemplateContent = new LiveRobotTalkTemplateContent();
		if (dto.getInsertFront()) {
			liveRobotTalkTemplateContent.setOrderNum(orderNum);
		} else {
			liveRobotTalkTemplateContent.setOrderNum(orderNum + 1);
		}
		liveRobotTalkTemplateContent.setTemplateId(templateId);
		liveRobotTalkTemplateContent.setRoleName(dto.getRoleName());
		liveRobotTalkTemplateContent.setContent(dto.getContent());
		boolean save = this.save(liveRobotTalkTemplateContent);
		if (save) {
			updateTalkTemplateContentRoleNum(templateId);
			updateTemplateContentOrder(templateId, orderNum, liveRobotTalkTemplateContent.getId(), dto.getInsertFront());
			return true;
		}
		return false;
	}

	@Override
	public void updateTalkTemplateContentRoleNum(Long templateId) {
		Integer roleNum = getTalkTemplateContentRoleNum(templateId);
		liveRobotTalkTemplateService.updateTalkTemplateContentRoleNum(templateId, roleNum);
	}

	private void updateTemplateContentOrder(Long templateId, Integer order, Long contentId, Boolean insertFront) {
		this.lambdaUpdate()
			.setSql("order_num = order_num + 1")
			.eq(LiveRobotTalkTemplateContent::getTemplateId, templateId)
			.ne(LiveRobotTalkTemplateContent::getId, contentId)
			.ge(insertFront, LiveRobotTalkTemplateContent::getOrderNum, order)
			.gt(!insertFront, LiveRobotTalkTemplateContent::getOrderNum, order)
			.update()
		;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "ImportRobotTalkTemplateContentLock:", param = "#templateId")
	public boolean importRobotTalkTemplateContent(Long templateId, List<RobotTalkTemplateContentExcelVo> excelVos) {
		int size = excelVos.size();
		Assert.state(size > 0, "模板內容為空");
		this.remove(Wrappers.lambdaQuery(LiveRobotTalkTemplateContent.class).eq(LiveRobotTalkTemplateContent::getTemplateId, templateId));
		LiveRobotTalkTemplateContent liveRobotTalkTemplateContent = null;
		List<LiveRobotTalkTemplateContent> list = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			RobotTalkTemplateContentExcelVo robotTalkTemplateContentExcelVo = excelVos.get(i);
			liveRobotTalkTemplateContent = new LiveRobotTalkTemplateContent();
			liveRobotTalkTemplateContent.setOrderNum(i + 1);
			liveRobotTalkTemplateContent.setTemplateId(templateId);
			liveRobotTalkTemplateContent.setRoleName(robotTalkTemplateContentExcelVo.getRoleName());
			liveRobotTalkTemplateContent.setContent(robotTalkTemplateContentExcelVo.getContent());
			list.add(liveRobotTalkTemplateContent);
		}
		if (list.size() > 0) {
			boolean saveBatch = this.saveBatch(list);
			if (saveBatch) {
				updateTalkTemplateContentRoleNum(templateId);
			}
			return saveBatch;
		}
		return false;
	}

	private Integer getTalkTemplateContentRoleNum(Long templateId) {
		Map<String, Object> result = this.getMap(Wrappers.<LiveRobotTalkTemplateContent>query()
			.select("count(DISTINCT role_name) as num")
			.lambda()
			.eq(LiveRobotTalkTemplateContent::getTemplateId, templateId));
		return Func.toInt(result.getOrDefault("num", 0));
	}
}
