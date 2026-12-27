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

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.excel.MovieWatchRecordsExcelVo;
import org.springblade.im.movie.entity.MovieWatchRecords;
import org.springblade.im.movie.vo.MovieWatchRecordsVO;

import java.util.List;

/**
 * 影片觀看記錄 服务类
 *
 * @author BladeX
 * @since 2021-10-22
 */
public interface IMovieWatchRecordsService extends IService<MovieWatchRecords> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param movieWatchRecords
	 * @return
	 */
	IPage<MovieWatchRecordsVO> selectMovieWatchRecordsPage(IPage<MovieWatchRecordsVO> page, MovieWatchRecordsVO movieWatchRecords);

    /**
     * 导出
     *
     * @param movieWatchRecords
     * @return
     */
    List<MovieWatchRecordsExcelVo> exportMovieWatchRecords(MovieWatchRecords movieWatchRecords);

}
