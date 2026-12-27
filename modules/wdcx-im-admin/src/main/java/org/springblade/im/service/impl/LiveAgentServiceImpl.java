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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.live.vo.LiveAgentVO;
import org.springblade.im.mapper.LiveAgentMapper;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 代理商 服务实现类
 *
 * @author BladeX
 * @since 2021-06-22
 */
@Service
public class LiveAgentServiceImpl extends ServiceImpl<LiveAgentMapper, LiveAgent> implements ILiveAgentService {

	@Autowired
	private IUserService userService;

	@Autowired
	private IUserRoleService userRoleService;

	@Autowired
	private ILiveUserService liveUserService;

	@Autowired
	private IVoiceChatUserService voiceChatUserService;

	@Autowired
	private IBusinessService businessService;

	@Override
	public IPage<LiveAgentVO> selectLiveAgentPage(IPage<LiveAgentVO> page, LiveAgentVO liveAgent) {
		return page.setRecords(baseMapper.selectLiveAgentPage(page, liveAgent));
	}

	public LiveAgent getLiveAgent(Long userId, Integer agentType) {
		return this.lambdaQuery().eq(LiveAgent::getUserId, userId).eq(LiveAgent::getAgentType, agentType).one();
	}

	@Override
	public List<LiveAgent> getLiveAgentList(Integer agentType, Integer checkoutPeriod, Integer status) {
		return this.lambdaQuery().eq(LiveAgent::getStatus, status).eq(LiveAgent::getAgentType, agentType).eq(LiveAgent::getCheckoutPeriod,checkoutPeriod).list();
	}

	@Override
	public LiveAgent getByUserId (Long userId,Integer agentType) {
		return lambdaQuery().eq(LiveAgent::getUserId,userId).eq(LiveAgent::getAgentType, agentType).last(" limit 1").one();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submitLiveAgent(LiveAgent liveAgent) {
		Long userId = liveAgent.getUserId();
		ImUser user = userService.getById(userId);
		if (Func.isEmpty(user)) {
			return R.fail("用戶不存在");
		}
		Integer agentType = liveAgent.getAgentType();
		Business business = null;
		if (agentType == 2) {
			business = businessService.getByUserId(liveAgent.getUserId());
			if (business == null) {
				return R.fail("还不是商家");
			}
		}
		boolean empty = Func.isEmpty(liveAgent.getId());
		if (empty) {
			LiveAgent agent = getLiveAgent(userId, agentType);
			if (Func.isNotEmpty(agent)) {
				return R.fail("已经是代理商");
			}
		}
		boolean update = this.saveOrUpdate(liveAgent);
		if (update) {
			boolean enable = IsEnable.isEnable(liveAgent.getStatus());
			if (enable) {
				// 设置代理商权限
				saveAgentRole(userId, agentType);
			}
			if (!enable) {
				// 清理代理商
				cleanAgent(userId, agentType);
			}
			if (agentType == 2 && empty) {
				// 创建分店账号
				Integer storesCount = liveAgent.getStoresCount();
				userService.generateBusinessUser(user, business, storesCount);
				businessService.updateBusinessAgent(userId);
			}
		}
		return R.status(update);
	}

	/**
	 * 保存权限
	 *
	 * @param userId
	 * @param agentType
	 * @return
	 */
	private void saveAgentRole(Long userId, Integer agentType) {
		String roleName;
		if (agentType == 0) {
			roleName = "播主代理商";
		} else if (agentType == 1) {
			roleName = "聲聊代理商";
		} else {
			roleName = "商家代理商";
		}
		userRoleService.saveUserRole(userId, roleName);
	}

	private void cleanAgent(Long userId, Integer agentType) {
		if (agentType == 0) {
			liveUserService.cleanAnchorAgent(userId);
			userRoleService.removeUserRole(userId, "播主代理商");
		} else if (agentType == 1) {
			voiceChatUserService.cleanVoiceChatUserAgent(userId);
			userRoleService.removeUserRole(userId, "聲聊代理商");
		} else if (agentType == 2) {
			businessService.cleanBusinessAgent(userId);
			userRoleService.removeUserRole(userId, "商家代理商");
		}
	}
}
