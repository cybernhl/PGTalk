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
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertActivityDTO;
import org.springblade.im.activity.dto.ConcertScheduleDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertActivityVO;
import org.springblade.im.activity.vo.ConcertScheduleVO;
import org.springblade.im.activity.vo.ConcertTicketVO;
import org.springblade.im.excel.ConcertActivityExcelVo;
import org.springblade.im.mapper.ConcertActivityMapper;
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
import java.util.stream.Collectors;

/**
 * 演唱會活動 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class ConcertActivityServiceImpl extends ServiceImpl<ConcertActivityMapper, ConcertActivity> implements IConcertActivityService {

	@Autowired
	private IConcertTicketService concertTicketService;
	@Autowired
	private IConcertScheduleService concertScheduleService;

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param schoolConcertActivity
	 * @return
	 */
	@Override
	public IPage<ConcertActivityVO> selectConcertActivityPage(IPage<ConcertActivityVO> page, ConcertActivityVO schoolConcertActivity) {
		return page.setRecords(baseMapper.selectConcertActivityPage(page, schoolConcertActivity));
	}

	@Override
	public List<ConcertActivityExcelVo> exportConcertActivity(ConcertActivity schoolConcertActivity) {
		return baseMapper.exportConcertActivity(Condition.getQueryWrapper(schoolConcertActivity));
	}


	@Override
	public ConcertActivity selectConcertActivityById(Long activityId) {
		return baseMapper.selectConcertActivityById(activityId);
	}

	@Transactional
	@Override
	public boolean saveConcertTicket(ConcertActivityDTO activityDTO) {
		ConcertActivity activity = getConcertTicket(activityDTO);
		//演唱會類型 0 校園演唱會 1 大型演唱會
		if (activity == null) {
			return false;
		}
		if (activity.getAnchorId() == null) {
			activity.setAnchorId(Long.valueOf(0));
		}
		boolean save = save(activity);
		if (!save) {
			return false;
		}
		if (ConcertActivityType.校園演唱會.getCode().equals(activity.getType())) {
			//校園演唱會門票
			List<ConcertTicket> schoolConcertTicketList = activityDTO.getConcertTicketList();
			for (ConcertTicket ticket : schoolConcertTicketList) {
				ticket.setActivityId(activity.getId());
				ticket.setRemainNum(ticket.getAmount());
			}
			concertTicketService.saveBatch(activityDTO.getConcertTicketList());
		}
		if (ConcertActivityType.大型演唱會.getCode().equals(activity.getType())) {
			//獲取場次信息
			List<ConcertScheduleDTO> concertScheduleList = activityDTO.getConcertScheduleList();
			concertScheduleList.stream().forEach(item -> {
				if (Func.isEmpty(item.getId())) {
					item.setActivityId(activity.getId());
					concertScheduleService.saveConcertSchedule(item);
				}
			});
		}
		return true;
	}

	@Transactional
	@Override
	@CacheEvict(cacheNames = "ConcertScheduleCache", key = "#activityDTO.id")
	public boolean updateConcertTicket(ConcertActivityDTO activityDTO) {
		ConcertActivity activity = getConcertTicket(activityDTO);
		if (activity == null) {
			return false;
		}
		if (activity.getAnchorId() == null) {
			activity.setAnchorId(Long.valueOf(0));
		}
		updateById(activity);
		//修改校園演唱會
		if (ConcertActivityType.校園演唱會.getCode().equals(activity.getType())) {
			//獲取詳情的票據信息
			List<ConcertTicket> schoolConcertTicketList = activityDTO.getConcertTicketList();
			if (Func.isNotEmpty(schoolConcertTicketList)) {
				//根據活動id獲取票據信息
				List<ConcertTicket> selectTicketList = concertTicketService.getListByActivityId(activityDTO.getId());
				List<ConcertTicket> updateList = new ArrayList<>();
				//修改票據
				for (ConcertTicket ticket : schoolConcertTicketList) {
					if (ticket.getId() == null) {
						ticket.setRemainNum(ticket.getAmount());
						updateList.add(ticket);
					}
				}
				//跟數據庫對比，是更新，還是刪除
				for (ConcertTicket ticket : selectTicketList) {
					//編輯的
					for (ConcertTicket concertTicket : schoolConcertTicketList) {
						if (concertTicket.getId() != null && concertTicket.getId().longValue() == ticket.getId()) {
							//更新
							concertTicket.setRemainNum(concertTicket.getAmount());
							updateList.add(concertTicket);
							break;
						}
					}
				}
				for (ConcertTicket ticket : updateList) {
					ticket.setActivityId(activity.getId());
				}
				concertTicketService.saveOrUpdateBatch(updateList);
			}
		}
		//大型演唱會
		if (ConcertActivityType.大型演唱會.getCode().equals(activity.getType())) {
			//獲取場次信息
			List<ConcertScheduleDTO> scheduleList = activityDTO.getConcertScheduleList();
				for (ConcertScheduleDTO concertScheduleDTO : scheduleList) {
					if (concertScheduleDTO.getId() == null){
						concertScheduleDTO.setActivityId(activity.getId());
						concertScheduleService.saveConcertSchedule(concertScheduleDTO);
					}
					if (concertScheduleDTO.getId() !=null){
						concertScheduleDTO.setActivityId(activity.getId());
						concertScheduleService.updateConcertSchedule(concertScheduleDTO);
					}
				}
		}
		return true;
	}

	@Override
	public ConcertActivityVO detail(ConcertActivity concertActivity) {
		ConcertActivity detail = getOne(Condition.getQueryWrapper(concertActivity));

		ConcertActivityVO schoolConcertActivityVO = new ConcertActivityVO();

		BeanUtil.copyProperties(detail, schoolConcertActivityVO);

		List<ConcertTicketVO> concertTicketVOList = new ArrayList<>();

		//獲取票數據
		List<ConcertTicket> concertTicketList = concertTicketService.getListByActivityId(detail.getId());
		List<ConcertTicket> collect = concertTicketList.stream().filter(a -> a.getIsDeleted() == 0).collect(Collectors.toList());
		for (ConcertTicket ticket : collect) {
			concertTicketVOList.add(BeanUtil.copyProperties(ticket, ConcertTicketVO.class));

		}
		schoolConcertActivityVO.setConcertTicketList(concertTicketVOList);

		return schoolConcertActivityVO;
	}

	@Override
	public ConcertActivityVO BigConcertDetail(ConcertActivity concertActivity) {
		ConcertActivity detail = getOne(Condition.getQueryWrapper(concertActivity));
		//通過活動查詢場次信息
		List<ConcertSchedule> scheduleList = concertScheduleService.getConcertScheduleList(detail.getId());
		ConcertActivityVO schoolConcertActivityVO = new ConcertActivityVO();
		BeanUtil.copyProperties(detail, schoolConcertActivityVO);
		//場次
		List<ConcertSchedule> concertScheduleList = new ArrayList<>();
		for (ConcertSchedule concertSchedule : scheduleList) {
			ConcertScheduleVO schedule = concertScheduleService.getConcertSchedule(concertSchedule);
			concertScheduleList.add(schedule);
		}
		schoolConcertActivityVO.setConcertScheduleList(concertScheduleList);
		return schoolConcertActivityVO;
	}

	@Override
	public boolean submitConcertTicket(ConcertActivityDTO activityDTO) {
		ConcertActivity activity = getConcertTicket(activityDTO);
		if (activity == null) {
			return false;
		}
		if (ConcertActivityType.校園演唱會.getCode().equals(activityDTO.getType())) {
			if (activityDTO.getConcertTicketList() == null || activityDTO.getConcertTicketList().isEmpty()) {
				return false;
			}
		}
		if (ConcertActivityType.大型演唱會.getCode().equals(activityDTO.getType())) {
			if (activityDTO.getConcertScheduleList() == null || activityDTO.getConcertScheduleList().isEmpty()) {
				return false;
			}
		}
		if (activity.getId() == null) {
			return saveConcertTicket(activityDTO);
		} else {
			return updateConcertTicket(activityDTO);
		}
	}


	private ConcertActivity getConcertTicket(ConcertActivityDTO activityDTO) {
		ConcertActivity concertActivity = BeanUtil.copyProperties(activityDTO, ConcertActivity.class);
		if (concertActivity == null) {
			return null;
		}
		if (ConcertActivityType.校園演唱會.getCode().equals(activityDTO.getType())) {
			List<ConcertTicket> schoolConcertTicketList = activityDTO.getConcertTicketList();
			if (activityDTO.getId() != null && Func.isEmpty(schoolConcertTicketList)) {
				// 更新操作
				return concertActivity;
			}
			if (Func.isEmpty(schoolConcertTicketList)) {
				return null;
			}
		}
		if (ConcertActivityType.大型演唱會.getCode().equals(activityDTO.getType())) {
			List<ConcertScheduleDTO> scheduleList = activityDTO.getConcertScheduleList();
			if (activityDTO.getId() != null && Func.isEmpty(scheduleList)) {
				return concertActivity;
			}
			if (Func.isEmpty(scheduleList)) {
				return null;
			}
		}
		return concertActivity;
	}

	@Override
	public boolean setConcertRefundRule(Long activityId, String refundDesc) {
		boolean update = this.lambdaUpdate().eq(ConcertActivity::getId, activityId).set(ConcertActivity::getRefundDesc, refundDesc).update();
		if (!update) {
			return false;
		}
		return true;
	}

	@Override
	public List<ConcertActivity> getBigConcertActivity() {
		return this.lambdaQuery().eq(ConcertActivity::getType,ConcertActivityType.大型演唱會.getCode()).eq(ConcertActivity::getStatus, IsEnable.enabled.getCode()).list();
	}

	@Override
	public void handlingExpiredConcertActivity() {
		LocalDateTime now = LocalDateTime.now();
		String date = now.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
		List<ConcertActivity> list = this.lambdaQuery().eq(ConcertActivity::getType, ConcertActivityType.校園演唱會.getCode())
			.eq(ConcertActivity::getStatus, IsEnable.enabled.getCode())
			.lt(ConcertActivity::getActivityDate, date).list();
		List<ConcertActivity> list1 = new ArrayList<>();
		if (list.size()>0){
			list.stream().forEach(item ->{
				item.setStatus(0);
				item.setUpdateTime(LocalDateTime.now());
				list1.add(item);
			});
		}
		saveOrUpdateBatch(list1);
	}
}
