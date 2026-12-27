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
import org.springblade.im.activity.entity.RecommendActivityStatistics;
import org.springblade.im.activity.vo.RecommendActivityStatisticsVO;

import java.util.List;

/**
 * 推荐活动統計 Mapper 接口
 *
 * @author BladeX
 * @since 2020-10-21
 */
public interface RecommendActivityStatisticsMapper extends BaseMapper<RecommendActivityStatistics> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param recommendActivityStatistics
	 * @return
	 */
	List<RecommendActivityStatisticsVO> selectRecommendActivityStatisticsPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<RecommendActivityStatistics> recommendActivityStatistics);

}
