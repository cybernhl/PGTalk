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

import org.springblade.im.operation.entity.AnnouncementMute;
import org.springblade.im.operation.vo.AnnouncementMuteVO;
import org.springblade.im.mapper.AnnouncementMuteMapper;
import org.springblade.im.service.IAnnouncementMuteService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.AnnouncementMuteExcelVo;

import java.util.List;

/**
 * 公告勿擾 服务实现类
 *
 * @author BladeX
 * @since 2021-12-01
 */
@Service
public class AnnouncementMuteServiceImpl extends ServiceImpl<AnnouncementMuteMapper, AnnouncementMute> implements IAnnouncementMuteService {

	@Override
	public IPage<AnnouncementMuteVO> selectAnnouncementMutePage(IPage<AnnouncementMuteVO> page, AnnouncementMuteVO announcementMute) {
		return page.setRecords(baseMapper.selectAnnouncementMutePage(page, announcementMute));
	}

    @Override
    public List<AnnouncementMuteExcelVo> exportAnnouncementMute(AnnouncementMute announcementMute) {
        return baseMapper.exportAnnouncementMute(Condition.getQueryWrapper(announcementMute));
    }
}
