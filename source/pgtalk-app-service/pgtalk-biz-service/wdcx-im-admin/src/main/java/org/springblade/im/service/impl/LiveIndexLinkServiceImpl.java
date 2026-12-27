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

import org.springblade.im.live.entity.LiveIndexLink;
import org.springblade.im.live.vo.LiveIndexLinkVO;
import org.springblade.im.mapper.LiveIndexLinkMapper;
import org.springblade.im.service.ILiveIndexLinkService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.LiveIndexLinkExcelVo;

import java.util.List;

/**
 * 直播首頁Live連接 服务实现类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Service
public class LiveIndexLinkServiceImpl extends ServiceImpl<LiveIndexLinkMapper, LiveIndexLink> implements ILiveIndexLinkService {

	@Override
	public IPage<LiveIndexLinkVO> selectLiveIndexLinkPage(IPage<LiveIndexLinkVO> page, LiveIndexLinkVO liveIndexLink) {
		return page.setRecords(baseMapper.selectLiveIndexLinkPage(page, liveIndexLink));
	}

    @Override
    public List<LiveIndexLinkExcelVo> exportLiveIndexLink(LiveIndexLink liveIndexLink) {
        return baseMapper.exportLiveIndexLink(Condition.getQueryWrapper(liveIndexLink));
    }
}
