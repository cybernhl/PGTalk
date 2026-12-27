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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.model.dto.ConcertTicketOrderDTO;
import org.springblade.activity.model.vo.ConcertTicketInfoVO;
import org.springblade.activity.service.IConcertTicketService;
import org.springblade.activity.service.ISchoolStudentMailService;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.enums.ConcertTicketType;
import org.springblade.im.mapper.ConcertTicketMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 演唱會門票 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class ConcertTicketServiceImpl extends ServiceImpl<ConcertTicketMapper, ConcertTicket> implements IConcertTicketService {

	@Autowired
	private ISchoolStudentMailService schoolStudentMailService;

	@Override
	public ConcertTicket getConcertTicket(Long ticketId) {
		return this.lambdaQuery()
			.eq(ConcertTicket::getId, ticketId)
			.eq(ConcertTicket::getIsDeleted, YesNoEnum.否.getCode()).one();
	}

	@Override
	public List<ConcertTicketInfoVO> getConcertTicketList(Long activityId, Long scheduleId) {
		List<ConcertTicket> list = this.lambdaQuery().eq(ConcertTicket::getActivityId, activityId).eq(ConcertTicket::getScheduleId, scheduleId).eq(ConcertTicket::getIsDeleted, YesNoEnum.否.getCode()).orderByAsc(ConcertTicket::getPrice).list();
		return list.stream().map(item -> {
			ConcertTicketInfoVO concertTicketInfoVO = new ConcertTicketInfoVO();
			concertTicketInfoVO.setTicketIcon(item.getTicketIcon());
			concertTicketInfoVO.setTicketId(item.getId());
			concertTicketInfoVO.setTicketName(item.getTicketName());
			concertTicketInfoVO.setTicketType(item.getTicketType());
			concertTicketInfoVO.setPrice(item.getPrice());
			concertTicketInfoVO.setRemainNum(item.getRemainNum());
			concertTicketInfoVO.setAttentionDesc(item.getAttentionDesc());
			return concertTicketInfoVO;
		}).collect(Collectors.toList());
	}

	@Override
	@RedisLock(value = "UpdateConcertTicketStockLock:", param = "#activityId+':'+#ticketId", type = LockType.REENTRANT)
	public boolean updateConcertTicketStock(Long activityId, Long ticketId, boolean isAdd) {
		boolean update = this.update(Wrappers.<ConcertTicket>lambdaUpdate()
			.eq(ConcertTicket::getActivityId, activityId)
			.eq(ConcertTicket::getId, ticketId)
			.gt(!isAdd, ConcertTicket::getRemainNum, 0)
			.setSql(isAdd, "remain_num = remain_num + 1")
			.setSql(!isAdd, "remain_num = remain_num - 1")
		);
		if (!update) {
			throw new ServiceException("門票已售罄");
		}
		return true;
	}

	@Override
	public boolean checkStudentUnionMember(ConcertTicketOrderDTO dto) {
		ConcertTicket concertTicket = getConcertTicket(dto.getTicketId());
		if (Func.isEmpty(concertTicket)) {
			return false;
		}
		String mail = dto.getMail();
		if (ConcertTicketType.學生票.getCode() == concertTicket.getTicketType() || ConcertTicketType.會員票.getCode() == concertTicket.getTicketType()) {
			int index = mail.lastIndexOf("@") + 1;
			String email = mail.substring(index);
			if (!email.equals(concertTicket.getMailService())) {
				return false;
			}
			if (ConcertTicketType.會員票.getCode() == concertTicket.getTicketType()) {
				if (!schoolStudentMailService.checkStudentUnionMember(dto.getActivityId(), dto.getFullName(), dto.getIdNumber(), mail)) {
					return false;
				}
			}
		}
		return true;
	}

	@Override
	public ConcertTicket getAccompanyTicket(Long activityId, Long scheduleId) {
		return this.lambdaQuery()
			.eq(ConcertTicket::getActivityId, activityId)
			.eq(ConcertTicket::getScheduleId, scheduleId)
			.eq(ConcertTicket::getTicketType, ConcertTicketType.身心障礙陪同票.getCode())
			.eq(ConcertTicket::getIsDeleted, YesNoEnum.否.getCode())
			.last("Limit 1").one();
	}
}
