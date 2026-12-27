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

import org.apache.ibatis.annotations.Select;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.movie.entity.MovieCategory;
import org.springblade.im.movie.vo.MovieCategoryVO;
import org.springblade.im.excel.MovieCategoryExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;
import java.util.Map;

/**
 * 電影分类表 Mapper 接口
 *
 * @author BladeX
 * @since 2022-03-08
 */
public interface MovieCategoryMapper extends BaseMapper<MovieCategory> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<MovieCategoryVO> selectMovieCategoryPage(IPage page, @Param(Constants.WRAPPER) Wrapper<MovieCategory> wrapper);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<MovieCategoryExcelVo> exportMovieCategory(@Param(Constants.WRAPPER) Wrapper<MovieCategory> wrapper);

    List<MovieCategoryVO> selectSecondaryMovieCategoryList(@Param("pid")Long pid,@Param("type")Integer type);

	List<Map<String, String>> selectMovieCategoryDetail(@Param("type")Integer type);
}
