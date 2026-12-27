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
import org.springblade.im.excel.ImUserExcelVO;
import org.springblade.im.excel.UserExcelVo;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.vo.ImUserVO;

import java.util.List;
import java.util.Map;

/**
 * 基础用户 Mapper 接口
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface UserMapper extends BaseMapper<ImUser> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param user
	 * @return
	 */
	List<ImUserVO> selectUserPage(IPage page, ImUserVO user);

	/**
	 * 获取导出用户数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<UserExcelVo> exportUser(@Param(Constants.WRAPPER) Wrapper<ImUser> queryWrapper);

	/**
	 * 自定义分页
	 * @param page
	 * @param queryWrapper
	 * @return
	 */
	List<ImUserVO> selectUserList(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<ImUser> queryWrapper);

	/**
	 * 获取朋友圈背景
	 * @param userId
	 * @return
	 */
	Map<String, Object> getFeedBackImage(@Param("userId") long userId);

	/**
	 * 獲取官方賬號
	 * @param userId
	 * @return
	 */
	List<ImUserVO> getOfficialAccount(@Param("userId") long userId);


	List<ImUser> getRandomUserList(@Param("minUserId") Long minUserId, @Param("maxUserId") Long maxUserId, @Param("limit") Integer limit, @Param("list") List<Long> list);

	/**
	 * 导出
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ImUserExcelVO> exportExcelImUser(@Param(Constants.WRAPPER) Wrapper<ImUser> queryWrapper);

	/**
	 * 批量插入
	 * @param list
	 */
	void batchUpdateUser(@Param("list") List<ImUser> list);
}
