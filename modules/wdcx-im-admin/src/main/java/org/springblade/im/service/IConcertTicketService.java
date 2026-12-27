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
package org.springblade.im.service;

import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertTicketVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.ConcertTicketExcelVo;

import java.util.List;

/**
 * 演唱會門票 服务类
 *
 * @author BladeX
 * @since 2022-02-09
 */
public interface IConcertTicketService extends IService<ConcertTicket> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param concertTicket
	 * @return
	 */
	IPage<ConcertTicketVO> selectConcertTicketPage(IPage<ConcertTicketVO> page, ConcertTicketVO concertTicket);

    /**
     * 导出
     *
     * @param concertTicket
     * @return
     */
    List<ConcertTicketExcelVo> exportConcertTicket(ConcertTicket concertTicket);

	/**
	 * 校園演唱會
	 * @param activityId
	 * @return
	 */
	List<ConcertTicket> getListByActivityId(Long activityId);

	/**
	 * 大型演唱會
	 */
	List<ConcertTicket> getBigConcertTicket(Long activityId,Long scheduleId);

	/**
	 * 大型演唱會詳情
	 */
	IPage<ConcertTicketVO> getBigConcertTicketList(IPage<ConcertTicketVO> page,Long activityId,Long scheduleId);

	List<ConcertTicketVO> getListBigConcertTicket(Long activityId,Long scheduleId);

	boolean setBigConcertScheduleTicket(Long activityId,Long scheduleId);

	boolean updateConcertTicketStock(Long activityId,Long scheduleId,Long ticketId);
}
