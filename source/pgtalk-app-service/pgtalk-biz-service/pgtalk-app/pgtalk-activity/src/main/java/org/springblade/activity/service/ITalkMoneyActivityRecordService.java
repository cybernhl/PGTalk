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
import org.springblade.im.activity.entity.TalkMoneyActivityRecord;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TalkMoney活动记录 服务类
 *
 * @author BladeX
 * @since 2021-05-07
 */
public interface ITalkMoneyActivityRecordService extends IService<TalkMoneyActivityRecord> {


    Integer sumPartakeActivityCount(Long userId, Integer activityType, LocalDateTime startTime, LocalDateTime endTime);

    boolean isExistReceiveAward(Long userId, Long associateUserId, Integer activityType);

	boolean isExistThatDayReceiveAward(Long userId, Long associateUserId, Integer activityType, LocalDateTime startTime, LocalDateTime endTime);

	BigDecimal sumActivityMoney(Long userId, LocalDateTime startTime, LocalDateTime endTime, boolean hasConsume);
}
