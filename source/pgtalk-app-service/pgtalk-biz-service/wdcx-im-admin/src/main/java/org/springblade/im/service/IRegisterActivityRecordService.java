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

import org.springblade.im.activity.dto.RegisterActivityRecordDTO;
import org.springblade.im.activity.entity.RegisterActivityRecord;
import org.springblade.im.activity.vo.RegisterActivityRecordVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 注册活动记录 服务类
 *
 * @author BladeX
 * @since 2020-09-18
 */
public interface IRegisterActivityRecordService extends IService<RegisterActivityRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param registerActivityRecord
	 * @return
	 */
	IPage<RegisterActivityRecordVO> selectRegisterActivityRecordPage(IPage<RegisterActivityRecordVO> page, RegisterActivityRecordDTO registerActivityRecord);

	void saveRegisterActivityRecord(Long activityId, Long userId, Long recommendId, BigDecimal amount, String associateId, Integer activityType,Integer giftType);

	boolean hasRecommend(Long recommendId, Long userId, Long activityId);

	BigDecimal getTotalBackAmount(Long activityId, Long recommendId);
}
