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

import org.springblade.im.live.entity.LiveIndexCustomizeContent;
import org.springblade.im.live.vo.LiveIndexCustomizeContentVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.LiveIndexCustomizeContentExcelVo;

import java.util.List;

/**
 * 直播首頁自定義內容 服务类
 *
 * @author BladeX
 * @since 2022-03-07
 */
public interface ILiveIndexCustomizeContentService extends IService<LiveIndexCustomizeContent> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveIndexCustomizeContent
	 * @return
	 */
	IPage<LiveIndexCustomizeContentVO> selectLiveIndexCustomizeContentPage(IPage<LiveIndexCustomizeContentVO> page, LiveIndexCustomizeContentVO liveIndexCustomizeContent);

    /**
     * 导出
     *
     * @param liveIndexCustomizeContent
     * @return
     */
    List<LiveIndexCustomizeContentExcelVo> exportLiveIndexCustomizeContent(LiveIndexCustomizeContent liveIndexCustomizeContent);

}
