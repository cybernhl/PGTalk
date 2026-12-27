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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springblade.im.excel.ImUserExcelVO;
import org.springblade.im.user.dto.ImUserDTO;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.excel.UserExcelVo;
import org.springblade.im.model.excel.SpreadUserExcelVo;
import org.springblade.im.user.vo.ImUserVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 基础用户 服务类
 *
 * @author Tyd
 * @since 2020-03-16
 */
public interface IUserService extends IService<ImUser> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param user
	 * @return
	 */
	IPage<ImUserVO> selectUserPage(IPage<ImUserVO> page, ImUserVO user);

	/**
	 * 根据手机号查询用户
	 * @param country
	 * @param mobile
	 * @return
	 */
	ImUser findByMobile(String country, String mobile);

	/**
	 * 导出用户
	 * @param user
	 * @return
	 */
	List<UserExcelVo> exportUser(Map<String, Object> user);

	/**
	 * 保存用户
	 * @param imUser
	 * @return
	 */
	R saveUser(ImUserDTO imUser);

    R generateUser(Integer generateNum);

    /**
	 * 统计注册用户
	 *
	 * @param date
	 * @return
	 */
	Integer sumUserRegisterTotal(Date date);

	/**
	 * 用戶列表
	 * @param page
	 * @param user
	 * @return
	 */
	IPage<ImUserVO> selectUserList(IPage<ImUserVO> page, Map<String, Object> user);

	IPage<ImUserVO> selectSpreadUserList(IPage<ImUser> page, Map<String, Object> user);

	List<SpreadUserExcelVo> exportSpreadUserList(Map<String, Object> user);

	void generateBusinessUser (ImUser parentUser, Business business, Integer storesCount);

	List<ImUser> getUserList(String startTime, String endTime, String excludeUserIds);

	List<Long> getUserIdList(Object... recommendUserIdList);

	List<ImUser> getUserList(List<Long> userIdList);

	/**
	 * 导出用戶通訊錄表
	 */
	List<ImUserExcelVO> exportExcelImUser(Map<String, Object> user);

	ImUser findMobileByUser(Long userId);
}
