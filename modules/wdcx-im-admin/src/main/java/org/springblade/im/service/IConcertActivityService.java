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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.dto.ConcertActivityDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.vo.ConcertActivityVO;
import org.springblade.im.activity.vo.ConcertTicketVO;
import org.springblade.im.excel.ConcertActivityExcelVo;

import java.util.List;

/**
 * 演唱會活動 服务类
 *
 * @author BladeX
 * @since 2022-02-09
 */
public interface IConcertActivityService extends IService<ConcertActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param schoolConcertActivity
	 * @return
	 */
	IPage<ConcertActivityVO> selectConcertActivityPage(IPage<ConcertActivityVO> page, ConcertActivityVO schoolConcertActivity);

    /**
     * 导出
     *
     * @param schoolConcertActivity
     * @return
     */
    List<ConcertActivityExcelVo> exportConcertActivity(ConcertActivity schoolConcertActivity);



	ConcertActivity selectConcertActivityById(Long activityId);


	boolean saveConcertTicket (ConcertActivityDTO activityDTO);

	boolean updateConcertTicket(ConcertActivityDTO activityDTO);

	ConcertActivityVO detail(ConcertActivity schoolConcertActivity);

	boolean submitConcertTicket(ConcertActivityDTO activityDTO);

	//大型演唱會詳情
	ConcertActivityVO BigConcertDetail(ConcertActivity concertActivity);

	//退票説明
	boolean setConcertRefundRule(Long activityId,String refundDesc);

	List<ConcertActivity> getBigConcertActivity();

	//處理過期校園演唱會
	void handlingExpiredConcertActivity();
}
