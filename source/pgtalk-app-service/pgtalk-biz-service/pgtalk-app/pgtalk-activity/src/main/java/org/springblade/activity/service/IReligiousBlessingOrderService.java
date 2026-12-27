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
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.activity.model.dto.BlessingOrderDTO;
import org.springblade.activity.model.dto.BlessingPayOrderDTO;
import org.springblade.activity.model.vo.BlessingOrderResultVO;
import org.springblade.im.activity.vo.ReligiousPayOrderVO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springframework.transaction.annotation.Transactional;

/**
 * 宗教祈福訂單 服务类
 *
 * @author BladeX
 * @since 2022-01-06
 */
public interface IReligiousBlessingOrderService extends IService<ReligiousBlessingOrder> {


    @Transactional(rollbackFor = Exception.class)
	Result<BlessingOrderResultVO> buildOrder(Long userId, BlessingOrderDTO blessingOrderDTO);

    @GlobalTransactional
    Result payOrder(Long userId, BlessingPayOrderDTO blessingPayOrderDTO);

	ReligiousPayOrderVO religiousBlessingPaySuccess(ReligiousBlessingOrder blessingOrder);

	Result cancelOrder(Long userId, BlessingPayOrderDTO blessingPayOrderDTO);
}
