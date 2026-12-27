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
import org.springblade.im.finance.dto.ConsumerDiscountActivityDTO;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;
import org.springblade.im.finance.vo.ConsumerDiscountActivityVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 消费优惠活动 服务类
 *
 * @author BladeX
 * @since 2020-12-09
 */
public interface IConsumerDiscountActivityService extends IService<ConsumerDiscountActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param complaintDiscountActivity
	 * @return
	 */
	IPage<ConsumerDiscountActivityVO> selectConsumerDiscountActivityPage(IPage<ConsumerDiscountActivityVO> page, ConsumerDiscountActivityVO complaintDiscountActivity);

	/**
	 * 详情
	 * @param activity
	 * @return
	 */
	R<ConsumerDiscountActivityVO> detail(ConsumerDiscountActivity activity);

	/**
	 * 提交
	 * @param activity
	 * @return
	 */
	R submit(ConsumerDiscountActivityDTO activity);

	/**
	 * 活动入口
	 * @return
	 */
	R consumerDiscountActivityEnableList();

	/**
	 * 更新活动入口配置
	 * @param key
	 * @param value
	 * @return
	 */
	R updateConsumerDiscountActivityEnable(String key, String value);
}
