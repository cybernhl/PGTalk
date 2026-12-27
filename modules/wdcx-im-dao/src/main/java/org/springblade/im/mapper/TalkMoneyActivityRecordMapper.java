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
import org.springblade.im.activity.entity.TalkMoneyActivityRecord;
import org.springblade.im.activity.vo.TalkMoneyActivityRecordVO;
import org.springblade.im.activity.vo.TalkMoneyActivitySummaryVO;
import org.springblade.im.excel.TalkMoneyActivityRecordExcelVo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * TalkMoney活动记录 Mapper 接口
 *
 * @author BladeX
 * @since 2021-05-07
 */
public interface TalkMoneyActivityRecordMapper extends BaseMapper<TalkMoneyActivityRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<TalkMoneyActivityRecordVO> selectTalkMoneyActivityRecordPage(IPage page, @Param(Constants.WRAPPER) Wrapper<TalkMoneyActivityRecordVO> wrapper);

	Integer isExistReceiveAward(@Param("userId") Long userId, @Param("associateUserId") Long associateUserId, @Param("activityType") Integer activityType);

	List<TalkMoneyActivitySummaryVO> selectTalkMoneyActivitySummaryPage(IPage page, @Param("userId") Long userId, @Param("todayBegTime") LocalDateTime todayBegTime, @Param("monthBegTime") LocalDateTime monthBegTime);

	Integer isExistThatDayReceiveAward(@Param("userId") Long userId, @Param("associateUserId") Long associateUserId, @Param("activityType") Integer activityType, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

	/**
	 * 导出
	 *
	 * @param wrapper
	 * @return
	 */
	List<TalkMoneyActivityRecordExcelVo> exportTalkMoneyActivityRecord(@Param(Constants.WRAPPER) Wrapper<TalkMoneyActivityRecord> wrapper);
}
