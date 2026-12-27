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

import org.springblade.im.movie.entity.MovieIndexModule;
import org.springblade.im.movie.vo.AppMovieModuleVO;
import org.springblade.im.movie.vo.MovieIndexModuleVO;
import org.springblade.im.excel.MovieIndexModuleExcelVo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import java.util.List;

/**
 * 首頁影視模塊 Mapper 接口
 *
 * @author BladeX
 * @since 2021-12-20
 */
public interface MovieIndexModuleMapper extends BaseMapper<MovieIndexModule> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param movieIndexModule
	 * @return
	 */
	List<MovieIndexModuleVO> selectMovieIndexModulePage(IPage page, MovieIndexModuleVO movieIndexModule);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<MovieIndexModuleExcelVo> exportMovieIndexModule(@Param(Constants.WRAPPER) Wrapper<MovieIndexModule> wrapper);

	List<AppMovieModuleVO> getMovieIndexModuleList(@Param(Constants.WRAPPER) Wrapper<MovieIndexModule> wrapper);

}
