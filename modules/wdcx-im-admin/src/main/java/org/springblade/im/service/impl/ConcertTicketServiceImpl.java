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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertTicketVO;
import org.springblade.im.mapper.ConcertTicketMapper;
import org.springblade.im.service.IConcertTicketService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ConcertTicketExcelVo;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 演唱會門票 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class ConcertTicketServiceImpl extends ServiceImpl<ConcertTicketMapper, ConcertTicket> implements IConcertTicketService {

	@Override
	public IPage<ConcertTicketVO> selectConcertTicketPage(IPage<ConcertTicketVO> page, ConcertTicketVO concertTicket) {
		return page.setRecords(baseMapper.selectConcertTicketPage(page, concertTicket));
	}

    @Override
    public List<ConcertTicketExcelVo> exportConcertTicket(ConcertTicket concertTicket) {
        return baseMapper.exportConcertTicket(Condition.getQueryWrapper(concertTicket));
    }

	@Override
	public List<ConcertTicket> getListByActivityId(Long activityId) {
		return this.lambdaQuery().eq(ConcertTicket::getActivityId, activityId).list();
	}

	@Override
	public List<ConcertTicket> getBigConcertTicket(Long activityId, Long scheduleId) {
		return this.lambdaQuery().eq(ConcertTicket::getActivityId,activityId).eq(ConcertTicket::getScheduleId,scheduleId).eq(ConcertTicket::getIsDeleted,0).list();
	}

	@Override
	public IPage<ConcertTicketVO> getBigConcertTicketList(IPage<ConcertTicketVO> page,Long activityId,Long scheduleId) {
		return  page.setRecords(baseMapper.selectBigConcertTicketList(page,activityId,scheduleId));
	}

	@Override
	public List<ConcertTicketVO> getListBigConcertTicket(Long activityId, Long scheduleId) {
		return baseMapper.selectListBigConcertTicket(activityId,scheduleId);
	}

	@Override
	public boolean setBigConcertScheduleTicket(Long activityId, Long scheduleId) {
		List<ConcertTicket> list = this.lambdaQuery().eq(ConcertTicket::getActivityId, activityId).eq(ConcertTicket::getScheduleId, scheduleId).eq(ConcertTicket::getIsDeleted, 0).list();
		List<Long> longs = list.stream().map(ConcertTicket::getId).collect(Collectors.toList());
		boolean update = this.lambdaUpdate().in(ConcertTicket::getId, longs).set(ConcertTicket::getIsDeleted, 1).update();
		if (!update){
			return false;
		}
		return true;
	}

	@Override
	public boolean updateConcertTicketStock(Long activityId, Long scheduleId, Long ticketId) {
		boolean update =this.update(Wrappers.<ConcertTicket>lambdaUpdate()
			.eq(ConcertTicket::getActivityId, activityId)
			.eq(ConcertTicket::getScheduleId,scheduleId)
			.eq(ConcertTicket::getId, ticketId)
			.setSql("remain_num = remain_num + 1"));
		if (!update) {
			throw new ServiceException("補票失敗");
		}
		return true;
	}
}
