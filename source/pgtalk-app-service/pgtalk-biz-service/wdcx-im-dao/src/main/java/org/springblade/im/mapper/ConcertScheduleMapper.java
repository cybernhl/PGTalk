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
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.vo.ConcertScheduleInfoVO;
import org.springblade.im.activity.vo.ConcertScheduleVO;
import org.springblade.im.excel.ConcertScheduleExcelVo;

import java.util.List;

/**
 * 演唱會場次 Mapper 接口
 *
 * @author BladeX
 * @since 2022-03-21
 */
public interface ConcertScheduleMapper extends BaseMapper<ConcertSchedule> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param concertSchedule
	 * @return
	 */
	List<ConcertScheduleVO> selectConcertSchedulePage(IPage page, ConcertScheduleVO concertSchedule);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<ConcertScheduleExcelVo> exportConcertSchedule(@Param(Constants.WRAPPER) Wrapper<ConcertSchedule> wrapper);

	List<ConcertScheduleInfoVO> getConcertScheduleList(@Param("userId") Long userId, @Param(Constants.WRAPPER) Wrapper<ConcertSchedule> wrapper);
}
