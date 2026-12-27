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
package org.springblade.im.wrapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.entity.UserRole;
import org.springblade.im.user.vo.UserRoleVO;
import org.springblade.system.cache.SysCache;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 好友列表包装类,返回视图层所需的字段
 *
 * @author Tyd
 * @since 2020-03-16
 */
public class UserRoleWrapper extends BaseEntityWrapper<UserRole, UserRoleVO>  {

	public static UserRoleWrapper build() {
		return new UserRoleWrapper();
 	}

	@Override
	public UserRoleVO entityVO(UserRole entity) {
		UserRoleVO userRoleVO = Objects.requireNonNull(BeanUtil.copy(entity, UserRoleVO.class));
		List<String> roleName = SysCache.getRoleNames(userRoleVO.getRoleId());
		userRoleVO.setRoleName(Func.join(roleName));
		return userRoleVO;
	}

	public UserRoleVO entityVO2(UserRoleVO userRoleVO) {
		List<String> roleName = SysCache.getRoleNames(userRoleVO.getRoleId());
		userRoleVO.setRoleName(Func.join(roleName));
		return userRoleVO;
	}

	/**
	 * 实体类集合包装
	 *
	 * @param list 实体类集合
	 * @return List<V>
	 */
	public List<UserRoleVO> listVO2(List<UserRoleVO> list) {
		return list.stream().map(this::entityVO2).collect(Collectors.toList());
	}

	/**
	 * 分页实体类集合包装
	 *
	 * @param pages 分页对象
	 * @return IPage<V>
	 */
	public IPage<UserRoleVO> pageVO2(IPage<UserRoleVO> pages) {
		List<UserRoleVO> records = listVO2(pages.getRecords());
		IPage<UserRoleVO> pageVo = new Page<>(pages.getCurrent(), pages.getSize(), pages.getTotal());
		pageVo.setRecords(records);
		return pageVo;
	}

}
