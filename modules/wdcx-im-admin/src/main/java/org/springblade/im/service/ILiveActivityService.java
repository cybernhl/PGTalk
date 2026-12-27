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

import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.vo.LiveActivityVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.LiveActivityExcelVo;

import java.util.List;

/**
 * 直播榜單活動 服务类
 *
 * @author BladeX
 * @since 2022-12-16
 */
public interface ILiveActivityService extends IService<LiveActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveActivity
	 * @return
	 */
	IPage<LiveActivityVO> selectLiveActivityPage(IPage<LiveActivityVO> page, LiveActivityVO liveActivity);

    /**
     * 导出
     *
     * @param liveActivity
     * @return
     */
    List<LiveActivityExcelVo> exportLiveActivity(LiveActivity liveActivity);

}
