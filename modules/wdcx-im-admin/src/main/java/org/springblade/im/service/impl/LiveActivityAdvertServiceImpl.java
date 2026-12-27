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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.LiveActivityAdvertExcelVo;
import org.springblade.im.live.entity.LiveActivityAdvert;
import org.springblade.im.live.vo.LiveActivityAdvertVO;
import org.springblade.im.mapper.LiveActivityAdvertMapper;
import org.springblade.im.service.ILiveActivityAdvertService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 直播活動广告 服务实现类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Service
public class LiveActivityAdvertServiceImpl extends ServiceImpl<LiveActivityAdvertMapper, LiveActivityAdvert> implements ILiveActivityAdvertService {

	@Override
	public IPage<LiveActivityAdvertVO> selectLiveActivityAdvertPage(IPage<LiveActivityAdvertVO> page, LiveActivityAdvertVO liveActivityAdvert) {
		return page.setRecords(baseMapper.selectLiveActivityAdvertPage(page, liveActivityAdvert));
	}

    @Override
    public List<LiveActivityAdvertExcelVo> exportLiveActivityAdvert(LiveActivityAdvert liveActivityAdvert) {
        return baseMapper.exportLiveActivityAdvert(Condition.getQueryWrapper(liveActivityAdvert));
    }

    @Override
    public boolean existCategoryAdvert(Long categoryId) {
        return this.lambdaQuery().eq(LiveActivityAdvert::getStatus, IsEnable.enabled.getCode()).apply("FIND_IN_SET({0},activity_type)", categoryId).last("Limit 1").count() > 1;
    }
}
