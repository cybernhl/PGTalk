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
package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.finance.model.bo.PtActivityConfigBO;
import org.springblade.finance.model.vo.BusinessActivityVO;
import org.springblade.im.finance.entity.BusinessPtActivity;
import org.springblade.im.user.entity.Business;

import java.util.List;

/**
 * PT活动 服务类
 *锁
 * @author BladeX
 * @since 2021-09-02
 */
public interface BusinessPtActivityService extends IService<BusinessPtActivity> {

	/**
	 * 获取最新的活动
	 * @return 活动
	 */
	PtActivityConfigBO getLatestBusinessPtActivityList(long businessId);

	/**
	 * 获取活动信息
	 * @param businessId 商家Id
	 * @return 活动信息
	 */
	BusinessActivityVO getActivityInfo(long userId, long businessId);
}
