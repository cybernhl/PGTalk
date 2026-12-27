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
package org.springblade.third.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.third.entity.CallTaxiRecord;

/**
 * 大車隊叫車記錄 服务类
 *
 * @author BladeX
 * @since 2021-12-08
 */
public interface ICallTaxiRecordService extends IService<CallTaxiRecord> {

	PgPage<CallTaxiRecord> getOrderList(Long userId, PageDTO pageDTO);

	CallTaxiRecord getCallTaxiOrder(Long userId, String orderId);

    CallTaxiRecord getCallTaxiOrder(String orderId);

    boolean existUndoneCallTaxiOrder(Long userId);

    CallTaxiRecord getLastItineraryOrder(Long userId);
}
