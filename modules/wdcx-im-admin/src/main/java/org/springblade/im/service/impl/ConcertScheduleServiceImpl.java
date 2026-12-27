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
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertScheduleDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertScheduleVO;
import org.springblade.im.activity.vo.ConcertTicketVO;
import org.springblade.im.excel.ConcertScheduleExcelVo;
import org.springblade.im.mapper.ConcertScheduleMapper;
import org.springblade.im.model.enums.ConcertActivityType;
import org.springblade.im.service.IConcertActivityService;
import org.springblade.im.service.IConcertScheduleService;
import org.springblade.im.service.IConcertTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 演唱會場次 服务实现类
 *
 * @author BladeX
 * @since 2022-03-21
 */
@Service
public class ConcertScheduleServiceImpl extends ServiceImpl<ConcertScheduleMapper, ConcertSchedule> implements IConcertScheduleService {

	@Autowired
	private IConcertTicketService concertTicketService;
	@Autowired
	private IConcertActivityService concertActivityService;


	@Override
	public IPage<ConcertScheduleVO> selectConcertSchedulePage(IPage<ConcertScheduleVO> page, ConcertScheduleVO concertSchedule) {
		return page.setRecords(baseMapper.selectConcertSchedulePage(page, concertSchedule));
	}

	@Override
	public List<ConcertScheduleExcelVo> exportConcertSchedule(ConcertSchedule concertSchedule) {
		return baseMapper.exportConcertSchedule(Condition.getQueryWrapper(concertSchedule));
	}

	@Override
	public List<ConcertSchedule> getConcertScheduleList(Long activityId) {
		return this.lambdaQuery().eq(ConcertSchedule::getActivityId, activityId).eq(ConcertSchedule::getIsDeleted, 0).list();
	}

	@Override
	public List<ConcertSchedule> getBigConcertScheduleList(Long activityId) {
		LocalDateTime now = LocalDateTime.now();
		String date = now.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
		String time = now.toLocalTime().plusMinutes(15).format(DateTimeFormatter.ofPattern("HH:mm"));
		return this.lambdaQuery().eq(ConcertSchedule::getActivityId, activityId)
			.eq(ConcertSchedule::getIsDeleted, 0)
			.and(item -> item.gt(ConcertSchedule::getActivityDate,date).or(item2 ->item2.eq(ConcertSchedule::getActivityDate, date).gt(ConcertSchedule::getEndTime, time)))
			.list();
	}

	@Override
	public Boolean delConcertSchedule(Long id, Long activityId) {
		boolean update = this.lambdaUpdate().eq(ConcertSchedule::getId, id).eq(ConcertSchedule::getActivityId, activityId).set(ConcertSchedule::getIsDeleted, 1).update();
		if (update){
			concertTicketService.setBigConcertScheduleTicket(activityId, id);
		}else {
			return false;
		}
		return true;
	}

	@Override
	public ConcertScheduleVO getConcertSchedule(ConcertSchedule concertSchedule) {
		ConcertScheduleVO concertScheduleVO = new ConcertScheduleVO();
		concertScheduleVO.setId(concertSchedule.getId());
		concertScheduleVO.setActivityId(concertSchedule.getActivityId());
		concertScheduleVO.setSchedule(concertSchedule.getSchedule());
		concertScheduleVO.setActivityDate(concertSchedule.getActivityDate());
		concertScheduleVO.setBeginTime(concertSchedule.getBeginTime());
		concertScheduleVO.setEndTime(concertSchedule.getEndTime());
		concertScheduleVO.setIsDeleted(concertSchedule.getIsDeleted());
		concertScheduleVO.setAddress(concertSchedule.getAddress());
		concertScheduleVO.setSeatImgs(concertSchedule.getSeatImgs());
		concertScheduleVO.setCreateTime(concertSchedule.getCreateTime());
		concertScheduleVO.setUpdateTime(concertSchedule.getUpdateTime());
		concertScheduleVO.setSort(concertSchedule.getSort());
		concertScheduleVO.setAttentionDesc(concertSchedule.getAttentionDesc());
		//獲取票券信息
		List<ConcertTicketVO> listBigConcertTicket = concertTicketService.getListBigConcertTicket(concertSchedule.getActivityId(), concertSchedule.getId());
		concertScheduleVO.setConcertTicketList(listBigConcertTicket);
		return concertScheduleVO;
	}

	@Override
	@Transactional
	public boolean saveConcertSchedule(ConcertScheduleDTO scheduleDTO) {
		ConcertSchedule concertSchedule = getConcertSchedule(scheduleDTO);
		if (concertSchedule == null) {
			return false;
		}
		concertSchedule.setActivityId(scheduleDTO.getActivityId());
		concertSchedule.setCreateTime(LocalDateTime.now());
		concertSchedule.setUpdateTime(LocalDateTime.now());
		boolean save = save(concertSchedule);
		if (!save) {
			return false;
		}
		List<ConcertTicket> concertTicketList = scheduleDTO.getConcertTicketList();
		//場次門票
		for (ConcertTicket ticket : concertTicketList) {
			ticket.setActivityId(scheduleDTO.getActivityId());
			ticket.setScheduleId(concertSchedule.getId());
			ticket.setConcertType(ConcertActivityType.大型演唱會.getCode());
			ticket.setRemainNum(ticket.getAmount());
		}
		return concertTicketService.saveBatch(scheduleDTO.getConcertTicketList());
	}

	@Override
	@CacheEvict(cacheNames = "ConcertScheduleDetailCache", key = "#scheduleDTO.id")
	public boolean updateConcertSchedule(ConcertScheduleDTO scheduleDTO) {
		ConcertSchedule concertSchedule = getConcertSchedule(scheduleDTO);
		if (concertSchedule == null) {
			return false;
		}
		updateById(concertSchedule);
		//獲取票券信息
		List<ConcertTicket> ticketList = scheduleDTO.getConcertTicketList();
		if (Func.isNotEmpty(ticketList)) {
			//票券信息
			List<ConcertTicket> BigTicketList = concertTicketService.getBigConcertTicket(scheduleDTO.getActivityId(), scheduleDTO.getId());
			List<ConcertTicket> updateBigTicketList = new ArrayList<>();
			for (ConcertTicket concertTicket : ticketList) {
				//新增
				if (concertTicket.getId() == null) {
					concertTicket.setRemainNum(concertTicket.getAmount());
					concertTicket.setConcertType(ConcertActivityType.大型演唱會.getCode());
					concertTicket.setCreateTime(LocalDateTime.now());
					updateBigTicketList.add(concertTicket);
				}
			}
			//對比數據庫
			for (ConcertTicket concertTicket : BigTicketList) {
				for (ConcertTicket ticket : ticketList) {
					if (ticket.getId() != null && ticket.getId().longValue() == concertTicket.getId()) {
						//更新
						concertTicket.setRemainNum(ticket.getAmount());
						concertTicket.setPrice(ticket.getPrice());
						concertTicket.setAmount(ticket.getAmount());
						concertTicket.setTicketIcon(ticket.getTicketIcon());
						concertTicket.setAttentionDesc(ticket.getAttentionDesc());
						concertTicket.setConcertType(ConcertActivityType.大型演唱會.getCode());
						concertTicket.setTicketType(ticket.getTicketType());
						concertTicket.setTicketName(ticket.getTicketName());
						updateBigTicketList.add(concertTicket);
						break;
					}
				}
			}
			for (ConcertTicket concertTicket : updateBigTicketList) {
				concertTicket.setUpdateTime(LocalDateTime.now());
				concertTicket.setScheduleId(scheduleDTO.getId());
				concertTicket.setActivityId(scheduleDTO.getActivityId());
			}
			concertTicketService.saveOrUpdateBatch(updateBigTicketList);
		}
		return true;
	}


	private ConcertSchedule getConcertSchedule(ConcertScheduleDTO scheduleDTO) {
		ConcertSchedule concertSchedule = BeanUtil.copyProperties(scheduleDTO, ConcertSchedule.class);
		if (concertSchedule == null) {
			return null;
		}
		//門票類型
		List<ConcertTicket> concertTicketList = scheduleDTO.getConcertTicketList();
		if (scheduleDTO.getId() != null && Func.isEmpty(concertTicketList)) {
			return concertSchedule;
		}
		if (Func.isEmpty(concertTicketList)) {
			return null;
		}
		return concertSchedule;
	}

	@Override
	public ConcertSchedule getConcertSchedule(Long id, Long activityId) {
		return this.lambdaQuery().eq(ConcertSchedule::getId,id).eq(ConcertSchedule::getActivityId,activityId).one();
	}

	@Override
	public void handlingExpiredBigConcertActivity() {
		List<ConcertActivity> bigList = concertActivityService.getBigConcertActivity();
		bigList.stream().forEach(item ->{
			List<ConcertSchedule> scheduleList = getBigConcertScheduleList(item.getId());
			if (scheduleList.size() == 0){
				item.setStatus(0);
				item.setUpdateTime(LocalDateTime.now());
				concertActivityService.updateById(item);
			}
		});
	}
}
