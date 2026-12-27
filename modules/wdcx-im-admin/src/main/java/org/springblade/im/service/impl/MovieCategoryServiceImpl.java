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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.group.entity.GroupMember;
import org.springblade.im.movie.dto.MovieCategoryDTO;
import org.springblade.im.movie.entity.MovieCategory;
import org.springblade.im.movie.vo.MovieCategoryVO;
import org.springblade.im.mapper.MovieCategoryMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.service.IMovieCategoryService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.support.Condition;
import org.springblade.im.excel.MovieCategoryExcelVo;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 電影分类表 服务实现类
 *
 * @author BladeX
 * @since 2022-03-08
 */
@Service
public class MovieCategoryServiceImpl extends ServiceImpl<MovieCategoryMapper, MovieCategory> implements IMovieCategoryService {

	@Override
	public IPage<MovieCategoryVO> selectMovieCategoryPage(IPage<MovieCategoryVO> page, MovieCategoryVO movieCategory) {
		QueryWrapper<MovieCategory> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.eq(MovieCategory::getPid, 0)
			.eq(MovieCategory::getIsDelete, 0)
			.eq(Func.isNotEmpty(movieCategory.getType()), MovieCategory::getType, movieCategory.getType())
			.like(Func.isNotEmpty(movieCategory.getCateName()), MovieCategory::getCateName, movieCategory.getCateName())
			.orderByAsc(MovieCategory::getSort)
			.orderByDesc(MovieCategory::getCreateTime);
		List<MovieCategoryVO> categoryVOS = baseMapper.selectMovieCategoryPage(page, queryWrapper);
		categoryVOS.stream().forEach(item -> {
			Long id = item.getId();
			List<MovieCategory> list = this.lambdaQuery().eq(MovieCategory::getPid, id).list();
			if (list.size() > 0) {
				item.setHasChildren(true);
			} else {
				item.setHasChildren(false);
			}
		});
		return page.setRecords(categoryVOS);
	}

	@Override
	public List<MovieCategoryExcelVo> exportMovieCategory(MovieCategory movieCategory) {
		return baseMapper.exportMovieCategory(Condition.getQueryWrapper(movieCategory));
	}

	@Override
	public boolean removeMovieCategory(String id, String pid, String type) {
		this.lambdaUpdate()
			.eq(MovieCategory::getType, Integer.valueOf(type))
			.eq(MovieCategory::getId, Long.valueOf(id))
			.eq(MovieCategory::getPid, Long.valueOf(pid))
			.set(MovieCategory::getIsDelete, 1)
			.update();
		boolean update = this.lambdaUpdate()
			.eq(MovieCategory::getId, Long.valueOf(id))
			.eq(MovieCategory::getType, Integer.valueOf(type))
			.eq(MovieCategory::getPid, pid)
			.set(MovieCategory::getIsDelete, 1)
			.update();
		if (!update) {
			return false;
		}
		return true;
	}

	@Override
	@Transactional
	public boolean saveMovieCategory(MovieCategoryDTO movieCategoryDTO) {
		MovieCategory movieCategory = BeanUtil.copyProperties(movieCategoryDTO, MovieCategory.class);
		if (movieCategory == null) {
			return false;
		}
		movieCategory.setCreateTime(LocalDateTime.now());
		movieCategory.setUpdateTime(LocalDateTime.now());
		movieCategory.setOperator(AuthUtil.getUserName());
		boolean save = save(movieCategory);
		if (!save) {
			return false;
		}
		return true;
	}

	@Transactional
	@Override
	public boolean updateMovieCategory(MovieCategoryDTO movieCategoryDTO) {
		MovieCategory movieCategory = BeanUtil.copyProperties(movieCategoryDTO, MovieCategory.class);
		if (movieCategory == null) {
			return false;
		}
		movieCategory.setUpdateTime(LocalDateTime.now());
		movieCategory.setOperator(AuthUtil.getUserName());
		boolean b = updateById(movieCategory);
		if (!b) {
			return false;
		}
		return true;
	}

	@Override
	public boolean submitMovieCategory(MovieCategoryDTO movieCategoryDTO) {
		if (movieCategoryDTO.getId() == null) {
			return saveMovieCategory(movieCategoryDTO);
		} else {
			return updateMovieCategory(movieCategoryDTO);
		}
	}

	@Override
	public List<MovieCategoryVO> getSecondaryMovieCategoryList(Long pid, Integer type) {
		List<MovieCategoryVO> categoryVOS = baseMapper.selectSecondaryMovieCategoryList(pid, type);
		categoryVOS.stream().forEach(item -> {
			Long id = item.getId();
			List<MovieCategory> list = this.lambdaQuery().eq(MovieCategory::getPid, id).list();
			if (list.size() > 0) {
				item.setHasChildren(true);
			} else {
				item.setHasChildren(false);
			}
		});
		return categoryVOS;
	}


}
