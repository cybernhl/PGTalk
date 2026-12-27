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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.excel.LiveRobotTalkTemplateContentExcelVo;
import org.springblade.im.live.dto.LiveRobotTalkTemplateContentDTO;
import org.springblade.im.live.entity.LiveRobotTalkTemplateContent;
import org.springblade.im.live.vo.LiveRobotTalkTemplateContentVO;
import org.springblade.im.model.excel.RobotTalkTemplateContentExcelVo;

import java.util.List;

/**
 * 直播機器人對話模板內容 服务类
 *
 * @author BladeX
 * @since 2022-06-08
 */
public interface ILiveRobotTalkTemplateContentService extends IService<LiveRobotTalkTemplateContent> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveRobotTalkTemplateContent
	 * @return
	 */
	IPage<LiveRobotTalkTemplateContentVO> selectLiveRobotTalkTemplateContentPage(IPage<LiveRobotTalkTemplateContentVO> page, LiveRobotTalkTemplateContentVO liveRobotTalkTemplateContent);

    /**
     * 导出
     *
     * @param liveRobotTalkTemplateContent
     * @return
     */
    List<LiveRobotTalkTemplateContentExcelVo> exportLiveRobotTalkTemplateContent(LiveRobotTalkTemplateContent liveRobotTalkTemplateContent);

	boolean insertTalkTemplateContent(LiveRobotTalkTemplateContentDTO dto);

	void updateTalkTemplateContentRoleNum(Long templateId);

	boolean importRobotTalkTemplateContent(Long templateId, List<RobotTalkTemplateContentExcelVo> excelVos);
}
