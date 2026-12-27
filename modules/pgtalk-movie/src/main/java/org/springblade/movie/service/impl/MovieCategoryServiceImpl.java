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
package org.springblade.movie.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.mapper.MovieCategoryMapper;
import org.springblade.im.movie.entity.MovieCategory;
import org.springblade.movie.model.MovieCategoryNodeVO;
import org.springblade.movie.service.IMovieCategoryService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 電影分类表 服务实现类
 *
 * @author BladeX
 * @since 2022-03-08
 */
@Service
public class MovieCategoryServiceImpl extends ServiceImpl<MovieCategoryMapper, MovieCategory> implements IMovieCategoryService {

	/**
	 * 獲取分類
	 */
	public List<MovieCategory> getMovieCategoryList(Integer type) {
		return this.lambdaQuery()
			.eq(MovieCategory::getType, type)
			.eq(MovieCategory::getIsShow, IsEnable.enabled.getCode())
			.eq(MovieCategory::getIsDelete, YesNoEnum.否.getCode())
			.orderByAsc(MovieCategory::getSort)
			.orderByDesc(MovieCategory::getCreateTime)
			.list();
	}

	@Override
	@Cacheable(cacheNames = "MovieCategoryTreeCache#86400", key = "#type", unless = "#result?.size() == 0")
	public List<MovieCategoryNodeVO> getMovieCategoryTree(Integer type) {
		List<MovieCategory> movieCategoryList = getMovieCategoryList(type);
		return movieCategoryList.stream()
			.filter(m -> m.getPid() == 0)
			.map(item -> {
				MovieCategoryNodeVO movieCategoryNodeVO = new MovieCategoryNodeVO();
				movieCategoryNodeVO.setId(item.getId());
				movieCategoryNodeVO.setPid(item.getPid());
				movieCategoryNodeVO.setCateName(item.getCateName());
				movieCategoryNodeVO.setPic(item.getPic());
				movieCategoryNodeVO.setChildList(getChildrens(movieCategoryNodeVO, movieCategoryList));
				return movieCategoryNodeVO;
			}).collect(Collectors.toList());
	}

	/**
	 * 獲取子分類
	 *
	 * @param nodeVO
	 * @param all
	 * @return
	 */
	private List<MovieCategoryNodeVO> getChildrens(MovieCategoryNodeVO nodeVO, List<MovieCategory> all) {
		return all.stream().filter(m -> Objects.equals(m.getPid(), nodeVO.getId()))
			.map(item -> {
				MovieCategoryNodeVO movieCategoryNodeVO = new MovieCategoryNodeVO();
				movieCategoryNodeVO.setId(item.getId());
				movieCategoryNodeVO.setPid(item.getPid());
				movieCategoryNodeVO.setCateName(item.getCateName());
				movieCategoryNodeVO.setPic(item.getPic());
				movieCategoryNodeVO.setChildList(getChildrens(movieCategoryNodeVO, all));
				return movieCategoryNodeVO;
			}).collect(Collectors.toList());
	}

	@Override
	public List<MovieCategory> getOneMovieCategory(String[] ids, Long pid, Integer type) {
		return this.lambdaQuery().in(MovieCategory::getId, ids).eq(MovieCategory::getPid, pid).eq(MovieCategory::getType, type).list();
	}

	@Override
	public Map<String, String> movieCategoryDetail(Integer type) {
		List<Map<String, String>> maps = baseMapper.selectMovieCategoryDetail(type);
		Map<String, String> map = new HashMap<>();
		maps.stream().forEach(item ->{
			map.put(Func.toStr(item.get("movieType")),Func.toStr(item.get("cate_name")));
		});
		return map;
	}
}
