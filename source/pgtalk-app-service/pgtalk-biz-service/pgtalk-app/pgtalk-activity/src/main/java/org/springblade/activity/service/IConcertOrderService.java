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
package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.activity.model.dto.ConcertPayOrderDTO;
import org.springblade.activity.model.dto.ConcertTicketOrderDTO;
import org.springblade.im.activity.vo.ConcertPayOrderResultVO;
import org.springblade.activity.model.vo.ConcertPlaceOrderResultVO;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.activity.dto.CreditCardPaySuccessDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.vo.UserConcertTicketInfoVO;
import org.springblade.im.third.enums.PayStatus;

/**
 * 演唱會訂單 服务类
 *
 * @author BladeX
 * @since 2022-02-09
 */
public interface IConcertOrderService extends IService<ConcertOrder> {


    ConcertOrder getConcertOrder(Long userId, String orderNo);

	boolean existConcertOrder(Long userId, Long activity, Long scheduleId, PayStatus payStatus);

	Result<ConcertPlaceOrderResultVO> placeOrder(Long userId, ConcertTicketOrderDTO dto);

	Result<ConcertPayOrderResultVO> payOrder(Long userId, ConcertPayOrderDTO dto);

	R<ConcertPayOrderResultVO> concertCreditCardPaySuccess(CreditCardPaySuccessDTO cardPaySuccessDTO);

	Result cancelOrder(Long userId, String orderNo);

	PgPage<UserConcertTicketInfoVO> getUserConcertTicketInfoList(Long userId, Integer ticketStatus, PageDTO pageDTO);

    UserConcertTicketInfoVO getUserConcertTicketInfoDetail(Long userId, String orderNo);

    Result<Boolean> wicket(Long userId, String orderNo);

	Result<UserConcertTicketInfoVO> getWicketTicketDetail(Long userId, String orderNo);

	void handlingExpiredConcertTickets();

	ConcertPlaceOrderResultVO getUnpaidOrder(Long userId);

	UserConcertTicketInfoVO getUserConcertOrderDetail(Long userId, Long activityId);

	boolean updateUserConcertOrderStatus(Long userId, String orderNo, Integer payStatus);
}
