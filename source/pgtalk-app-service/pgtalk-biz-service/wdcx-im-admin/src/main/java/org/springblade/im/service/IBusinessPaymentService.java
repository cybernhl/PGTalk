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
import org.springblade.im.user.entity.BusinessPayment;
import org.springblade.im.user.vo.BusinessPaymentVO;

import java.util.List;

/**
 * 商家收款方式 服务类
 *
 * @author BladeX
 * @since 2020-05-19
 */
public interface IBusinessPaymentService extends IService<BusinessPayment> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param businessPayment
	 * @return
	 */
	IPage<BusinessPaymentVO> selectBusinessPaymentPage(IPage<BusinessPaymentVO> page, BusinessPaymentVO businessPayment);

	/**
	 * 根據商家id獲取收款方式
	 * @param businessId
	 * @return
	 */
	List<BusinessPayment> getBusinessPaymentListByBusinessId(Long businessId);

	/**
	 * 根據商家id 和 結賬類型查詢
	 * @param userId
	 * @param type
	 * @return
	 */
	BusinessPayment getBusinessPayment(Long userId, Integer type);
}
