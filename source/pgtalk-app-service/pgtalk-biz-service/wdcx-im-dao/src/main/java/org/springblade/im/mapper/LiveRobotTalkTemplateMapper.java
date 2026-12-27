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
package org.springblade.im.mapper;

import org.springblade.im.live.entity.LiveRobotTalkTemplate;
import org.springblade.im.live.vo.LiveRobotTalkTemplateVO;
import org.springblade.im.excel.LiveRobotTalkTemplateExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;

/**
 * 直播機器人對話模板 Mapper 接口
 *
 * @author BladeX
 * @since 2022-06-08
 */
public interface LiveRobotTalkTemplateMapper extends BaseMapper<LiveRobotTalkTemplate> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveRobotTalkTemplate
	 * @return
	 */
	List<LiveRobotTalkTemplateVO> selectLiveRobotTalkTemplatePage(IPage page, LiveRobotTalkTemplateVO liveRobotTalkTemplate);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<LiveRobotTalkTemplateExcelVo> exportLiveRobotTalkTemplate(@Param(Constants.WRAPPER) Wrapper<LiveRobotTalkTemplate> wrapper);

}
