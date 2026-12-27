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
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.vo.DeliveryOrderDetailVO;
import org.springblade.third.model.lalamove.dto.LaLaMoveDeliveryOrderDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveOperateDTO;
import org.springblade.im.third.vo.DeliveryQuotationOrderVO;
import org.springblade.third.model.lalamove.vo.LaLaMoveOrderStatusNotifyVO;
import org.springblade.third.model.lalamove.vo.LalaMoveQuotationVO;
import org.springframework.transaction.annotation.Transactional;

/**
 * 外送订单 服务类
 *
 * @author BladeX
 * @since 2021-09-17
 */
public interface IDeliveryOrderService extends IService<DeliveryOrder> {

	Result payOrder(Long userId, LalaMoveOperateDTO dto);

	DeliveryOrder getDeliveryOrder(Long userId, String platformOrderNo);

	DeliveryOrder getDeliveryOrderById(Long userId, Long orderId);

	Result<DeliveryQuotationOrderVO> generateOrderQuotation(Long userId, LaLaMoveDeliveryOrderDTO deliveryOrder, boolean isGenerateOrders);

	Result<DeliveryQuotationOrderVO> checkPriceChange(DeliveryOrder deliveryOrder);

	R<DeliveryOrder> deliveryCreditCardPaySuccess(Long userId, String platformOrderNo, String extendData);

	@Transactional(rollbackFor = Exception.class)
	R<DeliveryTips> deliveryTipCreditCardPaySuccess(Long userId, String platformOrderNo);

	DeliveryQuotationOrderVO calculateCost(Long orderId, Long serviceTypeId, LalaMoveQuotationVO laLaMoveOrderData);

	Result cancelOrder(Long userId, LalaMoveOperateDTO dto);

	Result addTips(Long userId, LalaMoveOperateDTO dto);

	Result<LalaMoveQuotationVO> laLaMoveApi(LaLaMoveDeliveryOrderDTO deliveryOrder, String serviceType, boolean isQuotations);

	Result updateOrderStatus(LaLaMoveOrderStatusNotifyVO notifyVO);

	Result orderReplace(String currentTransactionId, String prevTransactionId);

	Result<PgPage<DeliveryOrderDetailVO>> orderList(Long userId, String address, Integer orderStatus, Integer pageNo);

	Result<DeliveryOrderDetailVO> orderDetail(Long userId, Long orderId);
}
