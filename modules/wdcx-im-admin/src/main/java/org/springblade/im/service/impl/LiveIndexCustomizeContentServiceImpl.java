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

import org.springblade.im.live.entity.LiveIndexCustomizeContent;
import org.springblade.im.live.vo.LiveIndexCustomizeContentVO;
import org.springblade.im.mapper.LiveIndexCustomizeContentMapper;
import org.springblade.im.service.ILiveIndexCustomizeContentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.LiveIndexCustomizeContentExcelVo;

import java.util.List;

/**
 * 直播首頁自定義內容 服务实现类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Service
public class LiveIndexCustomizeContentServiceImpl extends ServiceImpl<LiveIndexCustomizeContentMapper, LiveIndexCustomizeContent> implements ILiveIndexCustomizeContentService {

	@Override
	public IPage<LiveIndexCustomizeContentVO> selectLiveIndexCustomizeContentPage(IPage<LiveIndexCustomizeContentVO> page, LiveIndexCustomizeContentVO liveIndexCustomizeContent) {
		return page.setRecords(baseMapper.selectLiveIndexCustomizeContentPage(page, liveIndexCustomizeContent));
	}

    @Override
    public List<LiveIndexCustomizeContentExcelVo> exportLiveIndexCustomizeContent(LiveIndexCustomizeContent liveIndexCustomizeContent) {
        return baseMapper.exportLiveIndexCustomizeContent(Condition.getQueryWrapper(liveIndexCustomizeContent));
    }
}
