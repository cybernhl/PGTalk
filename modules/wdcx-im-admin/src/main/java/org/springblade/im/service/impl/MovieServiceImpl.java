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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.excel.MovieExcelVo;
import org.springblade.im.mapper.MovieMapper;
import org.springblade.im.movie.dto.MovieDTO;
import org.springblade.im.movie.entity.Movie;
import org.springblade.im.movie.entity.MovieSet;
import org.springblade.im.movie.vo.MovieSetVO;
import org.springblade.im.movie.vo.MovieVO;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.service.IAnnouncementMessageService;
import org.springblade.im.service.IAnnouncementService;
import org.springblade.im.service.IMovieService;
import org.springblade.im.service.IMovieSetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 影片 服务实现类
 *
 * @author BladeX
 * @since 2021-10-21
 */
@Service
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements IMovieService {

	@Autowired
	private IMovieSetService movieSetService;

	@Override
	public IPage<MovieVO> selectMoviePage(IPage<MovieVO> page, MovieVO movie) {
		return page.setRecords(baseMapper.selectMoviePage(page, movie));
	}

	@Override
	public List<MovieExcelVo> exportMovie(Movie movie) {
		return baseMapper.exportMovie(Condition.getQueryWrapper(movie));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean saveMovie(MovieDTO movieDTO) {
		Movie movie = getMovie(movieDTO);
		if (movie == null) {
			return false;
		}
		boolean save = save(movie);
		if (!save) {
			return false;
		}
		List<MovieSet> movieSetList = movieDTO.getMovieSetList();
		long count = movieSetList.stream().map(MovieSet::getEpisodeNumber).distinct().count();
		if (count < movieSetList.size()) {
			return false;
		}
		for (MovieSet movieSet : movieSetList) {
			movieSet.setMovieId(movie.getId());
		}
		return movieSetService.saveBatch(movieDTO.getMovieSetList());
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateMovie(MovieDTO movieDTO) {
		Movie movie = getMovie(movieDTO);
		if (movie == null) {
			return false;
		}
		List<MovieSet> movieSetList = movieDTO.getMovieSetList();
		if (Func.isNotEmpty(movieSetList)) {
			long count = movieSetList.stream().map(MovieSet::getEpisodeNumber).distinct().count();
			if (count < movieSetList.size()) {
				return false;
			}
			List<MovieSet> selectList = movieSetService.selectByMovieId(movie.getId());
			List<MovieSet> updateList = new ArrayList<>();
			List<Long> deletedList = new ArrayList<>();
			for (MovieSet movieSet : movieSetList) {
				movieSet.setMovieId(movie.getId());
				if (movieSet.getId() == null) {
					updateList.add(movieSet);
				}
			}
			for (MovieSet movieSet : selectList) {
				boolean flag = false;
				for (MovieSet set: movieSetList) {
					if (set.getId() != null && set.getId().longValue() == movieSet.getId()) {
						// 更新
						updateList.add(set);
						flag = true;
						break;
					}
				}
				if (!flag) {
					deletedList.add(movieSet.getId());
				}
			}
			if (deletedList.size() > 0) {
				movieSetService.update(Wrappers.<MovieSet>lambdaUpdate().in(MovieSet::getId, deletedList).set(MovieSet::getIsDeleted, YesNoEnum.是.getCode()));
			}
			movieSetService.saveOrUpdateBatch(updateList);
		}
		return updateById(movie);
	}

	@Override
	public boolean submitMovie(MovieDTO movieDTO) {
		if (movieDTO.getMovieSetList() == null || movieDTO.getMovieSetList().isEmpty()) {
			return false;
		}
		if (movieDTO.getId() == null) {
			return saveMovie(movieDTO);
		} else {
			return updateMovie(movieDTO);
		}
	}

	@Override
	public MovieVO detail(Movie movie) {
		Movie detail = getOne(Condition.getQueryWrapper(movie));
		MovieVO movieVO = new MovieVO();
		BeanUtil.copyProperties(detail, movieVO);
		List<MovieSetVO> movieSetVOList = new ArrayList<>();
		List<MovieSet> movieSetList = movieSetService.selectByMovieId(detail.getId());
		for (MovieSet movieSet : movieSetList) {
			movieSetVOList.add(BeanUtil.copyProperties(movieSet,MovieSetVO.class));
		}
		movieVO.setMovieSetList(movieSetVOList);
		return movieVO;
	}

	private Movie getMovie(MovieDTO movieDTO) {
		Movie movie = BeanUtil.copyProperties(movieDTO, Movie.class);
		if (movie == null) {
			return null;
		}
		List<MovieSet> movieSetList = movieDTO.getMovieSetList();
		if (movieDTO.getId() != null && Func.isEmpty(movieSetList)) { // 更新操作
			return movie;
		}
		if (Func.isEmpty(movieSetList)) {
			return null;
		}
		BigDecimal price = BigDecimal.ZERO;
		int duration = 0;
		for (MovieSet movieSet : movieSetList) {
			price = price.add(movieSet.getMovieSetPrice());
			duration += movieSet.getDuration();
		}
		movie.setIsPay(price.compareTo(BigDecimal.ZERO) > 0 ? 1 : 0);
		movie.setDuration(duration);
		movie.setSetSize(movieSetList.size());
		return movie;
	}

	@Transactional
	@Override
	public boolean setIsGoodMovie(Long id,Integer isGood) {
		Movie movie = this.lambdaQuery().eq(Movie::getId, id).one();
		//影片分類(一級分類)
		String movieCategory = movie.getMovieCategory();
		boolean update = this.lambdaUpdate().eq(Movie::getId, id).set(Movie::getIsGood, isGood).update();
		if (update){
			this.lambdaUpdate().ne(Movie::getId, id).eq(Movie::getMovieCategory,movieCategory).set(Movie::getIsGood,0).update();
		}
		return true;
	}
}
