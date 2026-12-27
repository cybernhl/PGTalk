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

import org.springblade.im.user.entity.SystemNoticeMute;
import org.springblade.im.user.vo.SystemNoticeMuteVO;
import org.springblade.im.mapper.SystemNoticeMuteMapper;
import org.springblade.im.service.ISystemNoticeMuteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.SystemNoticeMuteExcelVo;

import java.util.List;

/**
 * 系統通知提醒 服务实现类
 *
 * @author BladeX
 * @since 2022-01-14
 */
@Service
public class SystemNoticeMuteServiceImpl extends ServiceImpl<SystemNoticeMuteMapper, SystemNoticeMute> implements ISystemNoticeMuteService {

	@Override
	public IPage<SystemNoticeMuteVO> selectSystemNoticeMutePage(IPage<SystemNoticeMuteVO> page, SystemNoticeMuteVO systemNoticeMute) {
		return page.setRecords(baseMapper.selectSystemNoticeMutePage(page, systemNoticeMute));
	}

    @Override
    public List<SystemNoticeMuteExcelVo> exportSystemNoticeMute(SystemNoticeMute systemNoticeMute) {
        return baseMapper.exportSystemNoticeMute(Condition.getQueryWrapper(systemNoticeMute));
    }
}
