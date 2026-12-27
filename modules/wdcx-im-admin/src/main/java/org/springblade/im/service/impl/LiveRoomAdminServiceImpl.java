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

import org.springblade.im.live.entity.LiveRoomAdmin;
import org.springblade.im.live.vo.LiveRoomAdminVO;
import org.springblade.im.mapper.LiveRoomAdminMapper;
import org.springblade.im.service.ILiveRoomAdminService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.LiveRoomAdminExcelVo;

import java.util.List;

/**
 * 直播間管理員 服务实现类
 *
 * @author BladeX
 * @since 2022-04-26
 */
@Service
public class LiveRoomAdminServiceImpl extends ServiceImpl<LiveRoomAdminMapper, LiveRoomAdmin> implements ILiveRoomAdminService {

	@Override
	public IPage<LiveRoomAdminVO> selectLiveRoomAdminPage(IPage<LiveRoomAdminVO> page, LiveRoomAdminVO liveRoomAdmin) {
		return page.setRecords(baseMapper.selectLiveRoomAdminPage(page, liveRoomAdmin));
	}

    @Override
    public List<LiveRoomAdminExcelVo> exportLiveRoomAdmin(LiveRoomAdmin liveRoomAdmin) {
        return baseMapper.exportLiveRoomAdmin(Condition.getQueryWrapper(liveRoomAdmin));
    }
}
