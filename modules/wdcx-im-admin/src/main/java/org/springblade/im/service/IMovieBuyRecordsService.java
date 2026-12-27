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
import org.springblade.core.mp.support.Query;
import org.springblade.im.excel.MovieBuyRecordsExcelVo;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.vo.MovieBuyRecordsVO;

import java.util.List;
import java.util.Map;

/**
 * 影片購買記錄 服务类
 *
 * @author BladeX
 * @since 2021-10-22
 */
public interface IMovieBuyRecordsService extends IService<MovieBuyRecords> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param movieBuyRecords
	 * @return
	 */
	IPage<MovieBuyRecordsVO> selectMovieBuyRecordsPage(IPage<MovieBuyRecordsVO> page, MovieBuyRecordsVO movieBuyRecords);

    /**
     * 导出
     *
     * @param movieBuyRecords
     * @return
     */
    List<MovieBuyRecordsExcelVo> exportMovieBuyRecords(MovieBuyRecordsVO movieBuyRecords);

    IPage<MovieBuyRecords> selectMovieBuyRecords(Map<String, Object> movieBuyRecords, Query query);

}
