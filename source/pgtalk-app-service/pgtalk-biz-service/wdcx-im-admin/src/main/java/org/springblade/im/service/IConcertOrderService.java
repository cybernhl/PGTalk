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

import org.springblade.core.tool.api.R;
import org.springblade.im.activity.dto.ConcertOrderDTO;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.vo.ConcertOrderVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.ConcertOrderExcelVo;
import org.springblade.im.finance.vo.LineRechargeRecordVO;

import java.util.List;

/**
 * 演唱會訂單 服务类
 *
 * @author BladeX
 * @since 2022-02-09
 */
public interface IConcertOrderService extends IService<ConcertOrder> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param concertOrder
	 * @return
	 */
	IPage<ConcertOrderVO> selectConcertOrderPage(IPage<ConcertOrderVO> page, ConcertOrderDTO concertOrder);

    /**
     * 导出
     *
     * @param concertOrder
     * @return
     */
    List<ConcertOrderExcelVo> exportConcertOrder(ConcertOrder concertOrder);

	ConcertOrderVO detail(String id);

	/**
	 * 審核
	 * @param concertOrderVO
	 * @return
	 */
	R edit(ConcertOrderVO concertOrderVO);

	/**
	 * 處理演唱會過期訂單
	 */
	void handlingExpiredConcertOrder();
}
