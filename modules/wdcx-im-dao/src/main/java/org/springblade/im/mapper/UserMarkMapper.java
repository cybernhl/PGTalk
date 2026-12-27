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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.friend.entity.UserMark;
import org.springblade.im.friend.vo.UserMarkVO;

import java.util.List;
import java.util.Map;

/**
 * 用户标签管理 Mapper 接口
 *
 * @author BladeX
 * @since 2020-07-09
 */
public interface UserMarkMapper extends BaseMapper<UserMark> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userMark
	 * @return
	 */
	List<UserMarkVO> selectUserMarkPage(IPage page, UserMarkVO userMark);

	List<Map<String, Object>> selectUserMarkList(@Param("userId") long userId);

	List<Map<String, Object>> selectMarkUser(@Param("userId") long userId, @Param("markId") long markId);

}
