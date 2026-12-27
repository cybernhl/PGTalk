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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.PayStatus;
import org.springblade.im.excel.MovieBuyRecordsExcelVo;
import org.springblade.im.mapper.MovieBuyRecordsMapper;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.vo.MovieBuyRecordsVO;
import org.springblade.im.service.IMovieBuyRecordsService;
import org.springblade.im.third.enums.PayType;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 影片購買記錄 服务实现类
 *
 * @author BladeX
 * @since 2021-10-22
 */
@Service
public class MovieBuyRecordsServiceImpl extends ServiceImpl<MovieBuyRecordsMapper, MovieBuyRecords> implements IMovieBuyRecordsService {

	@Override
	public IPage<MovieBuyRecordsVO> selectMovieBuyRecordsPage(IPage<MovieBuyRecordsVO> page, MovieBuyRecordsVO movieBuyRecords) {
		QueryWrapper<MovieBuyRecordsVO> queryWrapper = getQueryWrapper(movieBuyRecords);
		return page.setRecords(baseMapper.selectMovieBuyRecordsPage(page, queryWrapper));
	}

	@Override
	public List<MovieBuyRecordsExcelVo> exportMovieBuyRecords(MovieBuyRecordsVO movieBuyRecords) {
		List<MovieBuyRecordsExcelVo> movieBuyRecordsExcelVos = new ArrayList<>();
		List<MovieBuyRecordsVO> list = baseMapper.selectMovieBuyRecordsPage(null, getQueryWrapper(movieBuyRecords));
		for (MovieBuyRecords records : list) {
			MovieBuyRecordsExcelVo excelVo = BeanUtil.copyProperties(records, MovieBuyRecordsExcelVo.class);
			excelVo.setCreateTime(records.getCreateTime().format(DateTimeFormatter.ofPattern(DateUtil.PATTERN_DATETIME)));
			if (records.getPayType() == PayType.信用卡.getCode()) {
				excelVo.setPayType(PayType.信用卡.name());
			} else if (records.getPayType() == PayType.PGP.getCode()) {
				excelVo.setPayType(PayType.PGP.name());
			}
			movieBuyRecordsExcelVos.add(excelVo);
		}
		return movieBuyRecordsExcelVos;
	}

	@Override
	public IPage<MovieBuyRecords> selectMovieBuyRecords(Map<String, Object> movieBuyRecords, Query query) {
		return page(Condition.getPage(query), getWrapper(movieBuyRecords));
	}

	private LambdaQueryWrapper<MovieBuyRecords> getWrapper(Map<String, Object> movieBuyRecords) {
		return Condition.getQueryWrapper(movieBuyRecords, MovieBuyRecords.class).lambda()
			.eq(MovieBuyRecords::getStatus, PayStatus.SUCCESS.getCode())
			.orderByDesc(MovieBuyRecords::getCreateTime);
	}

	public QueryWrapper<MovieBuyRecordsVO> getQueryWrapper(MovieBuyRecordsVO movieBuyRecords) {
		QueryWrapper<MovieBuyRecordsVO> queryWrapper = Condition.getQueryWrapper(movieBuyRecords);
		return queryWrapper
			.eq("r.status",PayStatus.SUCCESS.getCode())
			.gt(Func.isNotEmpty(movieBuyRecords.getStartTime()), "r.create_time", movieBuyRecords.getStartTime())
			.le(Func.isNotEmpty(movieBuyRecords.getEndTime()), "r.create_time", movieBuyRecords.getEndTime())
			.eq(Func.isNotEmpty(movieBuyRecords.getUserId()), "r.user_id", movieBuyRecords.getUserId())
			.like(Func.isNotEmpty(movieBuyRecords.getNickName()), "nickName", movieBuyRecords.getNickName())
			.eq(Func.isNotEmpty(movieBuyRecords.getMovieSetId()),"movie_set_id",movieBuyRecords.getMovieSetId())
			.like(Func.isNotEmpty(movieBuyRecords.getMovieName()),"m.movie_name",movieBuyRecords.getMovieName())
			.eq(Func.isNotEmpty(movieBuyRecords.getPayType()),"pay_type",movieBuyRecords.getPayType())
			.orderByDesc("r.create_time");
	}
}
