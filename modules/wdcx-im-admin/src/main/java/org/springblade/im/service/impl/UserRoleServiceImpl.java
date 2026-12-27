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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.im.user.entity.UserRole;
import org.springblade.im.mapper.UserRoleMapper;
import org.springblade.im.service.IUserRoleService;
import org.springblade.im.user.vo.UserRoleVO;
import org.springblade.system.cache.SysCache;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * IM用户角色关联表 服务实现类
 *
 * @author BladeX
 * @since 2020-09-09
 */
@Service
public class UserRoleServiceImpl extends ServiceImpl<UserRoleMapper, UserRole> implements IUserRoleService {

	@Override
	public IPage<UserRoleVO> selectUserRolePage(IPage<UserRoleVO> page, UserRole userRole) {
		QueryWrapper<UserRole> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda().eq(Func.isNotEmpty(userRole.getUserId()), UserRole::getUserId, userRole.getUserId()).orderByDesc(UserRole::getId);
		return page.setRecords(baseMapper.selectUserRolePage(page, queryWrapper));
	}

	@Override
	public List<UserRole> getUserRoleList(Long userId) {
		return this.lambdaQuery().eq(UserRole::getUserId, userId).list();
	}

	private List<UserRole> getUserRole(Long userId, String[] ids) {
		return this.lambdaQuery().eq(UserRole::getUserId, userId).in(UserRole::getRoleId, ids).list();
	}

	@Override
	public boolean removeUserRole(Long userId, String roleNames) {
		String roleIds = SysCache.getRoleIds(AuthUtil.getTenantId(), roleNames);
		String[] ids = Func.split(roleIds, StringPool.COMMA);
		List<UserRole> userRoleList = getUserRole(userId, ids);
		List<Long> list = userRoleList.stream().map(UserRole::getId).collect(Collectors.toList());
		return this.removeByIds(list);
	}

	@Override
	public boolean saveUserRole(Long userId, String roleNames) {
		String roleIds = SysCache.getRoleIds(AuthUtil.getTenantId(), roleNames);
		String[] ids = Func.split(roleIds, StringPool.COMMA);
		List<UserRole> userRoleList = getUserRole(userId, ids);
		List<String> list;
		if (userRoleList.size() > 0) {
			Set<String> userRoles = userRoleList.stream().map(UserRole::getRoleId).collect(Collectors.toSet());
			list = Arrays.asList(ids).stream().filter(item -> !userRoles.contains(item)).collect(Collectors.toList());
		} else {
			list = Arrays.asList(ids);
		}
		for (String roleId : list) {
			UserRole userRole = new UserRole();
			userRole.setUserId(userId);
			userRole.setRoleId(roleId);
			this.save(userRole);
		}
		return true;
	}
}
