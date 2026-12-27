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

import org.springblade.im.live.entity.LiveActivityAdvert;
import org.springblade.im.live.vo.LiveActivityAdvertVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.LiveActivityAdvertExcelVo;

import java.util.List;

/**
 * 直播活動广告 服务类
 *
 * @author BladeX
 * @since 2022-12-16
 */
public interface ILiveActivityAdvertService extends IService<LiveActivityAdvert> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveActivityAdvert
	 * @return
	 */
	IPage<LiveActivityAdvertVO> selectLiveActivityAdvertPage(IPage<LiveActivityAdvertVO> page, LiveActivityAdvertVO liveActivityAdvert);

    /**
     * 导出
     *
     * @param liveActivityAdvert
     * @return
     */
    List<LiveActivityAdvertExcelVo> exportLiveActivityAdvert(LiveActivityAdvert liveActivityAdvert);

    boolean existCategoryAdvert(Long categoryId);
}
