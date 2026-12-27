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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertOrderDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.feign.IActivityClient;
import org.springblade.im.activity.vo.ConcertOrderVO;
import org.springblade.im.finance.enums.LineRechargeStatus;
import org.springblade.im.mapper.ConcertOrderMapper;
import org.springblade.im.model.enums.ConcertActivityType;
import org.springblade.im.model.enums.ConcertOrderAuditStatus;
import org.springblade.im.mq.producer.ProducerManger;
import org.springblade.im.mq.sender.FanoutSender;
import org.springblade.im.service.IConcertActivityService;
import org.springblade.im.service.IConcertOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.service.IConcertScheduleService;
import org.springblade.im.service.IConcertTicketService;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.util.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.ConcertOrderExcelVo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 演唱會訂單 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class ConcertOrderServiceImpl extends ServiceImpl<ConcertOrderMapper, ConcertOrder> implements IConcertOrderService {

	@Autowired
	private IConcertActivityService activityService;
	@Autowired
	private IActivityClient activityClient;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private IConcertScheduleService scheduleService;
	@Autowired
	private IConcertTicketService concertTicketService;

	@Override
	public IPage<ConcertOrderVO> selectConcertOrderPage(IPage<ConcertOrderVO> page, ConcertOrderDTO concertOrder) {
		QueryWrapper<ConcertOrder> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.between(Func.isNotEmpty(concertOrder.getStartTime()) && Func.isNotEmpty(concertOrder.getEndTime()), ConcertOrder::getPayTime, concertOrder.getStartTime(), concertOrder.getEndTime())
			.eq(Func.isNotEmpty(concertOrder.getUserId()), ConcertOrder::getUserId, concertOrder.getUserId())
			.eq(Func.isNotEmpty(concertOrder.getTicketType()),ConcertOrder::getTicketType,concertOrder.getTicketType())
			.eq(Func.isNotEmpty(concertOrder.getPayStatus()), ConcertOrder::getPayStatus, concertOrder.getPayStatus())
			.eq(Func.isNotEmpty(concertOrder.getConcertType()),ConcertOrder::getConcertType,concertOrder.getConcertType())
			.eq(Func.isNotEmpty(concertOrder.getAuditStatus()),ConcertOrder::getAuditStatus,concertOrder.getAuditStatus())
			.orderByDesc(ConcertOrder::getCreateTime);
		return page.setRecords(baseMapper.selectConcertOrderPage(page,queryWrapper));
	}

    @Override
    public List<ConcertOrderExcelVo> exportConcertOrder(ConcertOrder schoolConcertOrder) {
        return baseMapper.exportConcertOrder(Condition.getQueryWrapper(schoolConcertOrder));
    }

	@Override
	public ConcertOrderVO detail(String id) {
		ConcertOrderVO concertOrderVO = baseMapper.selectConcertOrderById(id);
		if (ConcertActivityType.大型演唱會.getCode().equals(concertOrderVO.getConcertType())){
			Long scheduleId = concertOrderVO.getScheduleId();
			Long activityId = concertOrderVO.getActivityId();
			ConcertSchedule concertSchedule = scheduleService.getConcertSchedule(scheduleId, activityId);
			concertOrderVO.setActivityDate(concertSchedule.getActivityDate());
			concertOrderVO.setBeginTime(concertSchedule.getBeginTime());
			concertOrderVO.setEndTime(concertSchedule.getEndTime());
		}
		return concertOrderVO;
	}


	@Override
	public R edit(ConcertOrderVO concertOrderVO) {
		//根據id，查詢數據
		ConcertOrder result = this.getById(concertOrderVO.getId());
		if(null == result){
			return R.fail("審核訂單不存在");
		}
		if(ConcertOrderAuditStatus.ING.getCode().compareTo(result.getAuditStatus()) != 0){
			return R.fail("訂單不能重複進行審批");
		}
		Long userId = result.getUserId();
		ImUser user = PGTalkUserCache.getImUser(userId);
		result.setAuditStatus(concertOrderVO.getAuditStatus());
		result.setAuditRemark(concertOrderVO.getAuditRemark());
		result.setAuditTime(LocalDateTime.now());
		boolean update = this.updateById(result);
		if(update){
			//發送審核通知
			ImMessage msg = msgFactory.concertTicketReviewNotice(user, concertOrderVO.getAuditStatus(), concertOrderVO.getAuditRemark(), LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
			producerManger.sendForwardAndStoreMsg(msg, userId);
			//審核成功
			if(ConcertOrderAuditStatus.SUCCESS.getCode().compareTo(concertOrderVO.getAuditStatus()) == 0){
				// 訂單監聽 超時沒付款自動取消
				fanoutSender.sendConcertPlaceOrderMsg(result, Func.toInt(TimeUnit.DAYS.toSeconds(2)));
			}
			//審核失敗
			if(ConcertOrderAuditStatus.FILE.getCode().compareTo(concertOrderVO.getAuditStatus()) == 0){
				result.setPayStatus(3);
				concertTicketService.updateConcertTicketStock(concertOrderVO.getActivityId(),concertOrderVO.getScheduleId(),concertOrderVO.getTicketId());
			}
			return R.success("審核成功");
		}else{
			return R.fail("審核失敗");
		}
	}

	/**
	 * 審核未付款
	 */
	@Override
	public void handlingExpiredConcertOrder() {
		LocalDateTime now = LocalDateTime.now();
		String date = now.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
		String time = now.toLocalTime().plusMinutes(15).format(DateTimeFormatter.ofPattern("HH:mm"));
		List<ConcertOrder> list = baseMapper.getExpiredUserConcertTicketInfoList(date, time);
		list.forEach(item ->{
			item.setPayStatus(3);
			item.setTicketStatus(2);
			updateById(item);
		});
	}
}
