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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.vo.ConcertOrderVO;
import org.springblade.im.activity.vo.UserConcertTicketInfoVO;
import org.springblade.im.excel.ConcertOrderExcelVo;

import java.util.List;

/**
 * 演唱會訂單 Mapper 接口
 *
 * @author BladeX
 * @since 2022-02-09
 */
public interface ConcertOrderMapper extends BaseMapper<ConcertOrder> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<ConcertOrderVO> selectConcertOrderPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<ConcertOrder> wrapper);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<ConcertOrderExcelVo> exportConcertOrder(@Param(Constants.WRAPPER) Wrapper<ConcertOrder> wrapper);

	ConcertOrderVO selectConcertOrderById(@Param("id") String id);

	List<UserConcertTicketInfoVO> getUserConcertTicketInfoList(@Param("page") IPage page, @Param("userId") Long userId, @Param("ticketStatus") Integer ticketStatus);

	UserConcertTicketInfoVO getUserConcertTicketInfoDetail(@Param("userId") Long userId, @Param("orderNo") String orderNo);

	List<ConcertOrder> getConcertExpiredOrderList(@Param("date") String date, @Param("time") String time);

	UserConcertTicketInfoVO getUserConcertOrderDetail(@Param("userId") Long userId, @Param("activityId") Long activityId);

	UserConcertTicketInfoVO getUnpaidOrder(@Param("userId") Long userId);

	UserConcertTicketInfoVO getWicketTicketDetail(@Param("orderNo") String orderNo);

	List<ConcertOrder> getExpiredUserConcertTicketInfoList(@Param("date")String date,@Param("time")String time);
}
