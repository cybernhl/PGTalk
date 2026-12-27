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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.excel.UserRealAuthExcelVo;
import org.springblade.im.mapper.UserRealAuthMapper;
import org.springblade.im.service.IUserBankCardService;
import org.springblade.im.service.IUserRealAuthService;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.dto.UserRealAuthDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.im.user.feign.IUserBankCardClient;
import org.springblade.im.user.vo.UserRealAuthVO;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 实名认证 服务实现类
 *
 * @author BladeX
 * @since 2020-11-02
 */
@Service
public class UserRealAuthServiceImpl extends ServiceImpl<UserRealAuthMapper, UserRealAuth> implements IUserRealAuthService {

	@Autowired
	private IUserBankCardService userBankCardService;

	@Autowired
	private IUserService userService;

	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Autowired
	private IUserBankCardClient userBankCardClient;

	@Override
	public IPage<UserRealAuthVO> selectUserRealAuthPage(IPage<UserRealAuthVO> page, UserRealAuthDTO userRealAuth) {
		QueryWrapper<UserRealAuth> queryWrapper = getUserRealAuthQueryWrapper(userRealAuth);
		return page.setRecords(baseMapper.selectUserRealAuthPage(page, queryWrapper));
	}

	private QueryWrapper<UserRealAuth> getUserRealAuthQueryWrapper(UserRealAuthDTO userRealAuth) {
		QueryWrapper<UserRealAuth> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(userRealAuth.getNickName()), "ura.nickName", userRealAuth.getNickName())
			.eq(Func.isNotEmpty(userRealAuth.getStatus()), "ura.status", userRealAuth.getStatus())
			.like(Func.isNotBlank(userRealAuth.getBankCardNo()), "ubc.card_no", userRealAuth.getBankCardNo())
			.like(Func.isNotBlank(userRealAuth.getAccount()), "ubc.account", userRealAuth.getAccount())
			.like(Func.isNotBlank(userRealAuth.getBankName()), "ubc.bank_name", userRealAuth.getBankName())
			.like(Func.isNotBlank(userRealAuth.getBankBranchName()), "ubc.bank_branch_name", userRealAuth.getBankBranchName())
			.eq(Func.isNotEmpty(userRealAuth.getUserId()), "ura.user_id", userRealAuth.getUserId())
			.like(Func.isNotBlank(userRealAuth.getCardNo()), "ura.card_no", userRealAuth.getCardNo())
			.between(Func.isNotEmpty(userRealAuth.getStartTime()) && Func.isNotEmpty(userRealAuth.getEndTime()), "ura.create_time", userRealAuth.getStartTime(), userRealAuth.getEndTime())
			.groupBy("ura.id")
			.orderByDesc("ura.create_time")
			.lambda()
			.eq(Func.isNotEmpty(userRealAuth.getType()), UserRealAuth::getType, userRealAuth.getType())
			.like(Func.isNotBlank(userRealAuth.getContactNumber()), UserRealAuth::getContactNumber, userRealAuth.getContactNumber())
			.like(Func.isNotBlank(userRealAuth.getRealName()), UserRealAuth::getRealName, userRealAuth.getRealName())
		;
		return queryWrapper;
	}

	@Override
	public R<UserRealAuthVO> detail(UserRealAuth userRealAuth) {
		if (Func.isEmpty(userRealAuth.getId())) {
			return R.fail("数据不存在");
		}
		QueryWrapper<UserRealAuth> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("ura.id", userRealAuth.getId());
		queryWrapper.groupBy("ura.id");
		return R.data(baseMapper.userRealAuthDetail(queryWrapper));
	}

	@Override
	public R review(UserRealAuth userRealAuth) {
		userRealAuth.setOperator(AuthUtil.getUserName());
		userRealAuth.setReviewTime(LocalDateTime.now());
		if (userRealAuth.getStatus() == 0) {
			return R.fail("請選擇審核結果");
		}
		boolean update = this.saveOrUpdate(userRealAuth);
		if (userRealAuth.getStatus() == 1) {
			// 标记已实名
			userService.update(Wrappers.<ImUser>lambdaUpdate().eq(ImUser::getId, userRealAuth.getId()).set(ImUser::getIsAuth, 1));
		}
		if (update) {
			LambdaUpdateWrapper<UserBankCard> wrapper = Wrappers.lambdaUpdate();
			wrapper.eq(UserBankCard::getUserId, userRealAuth.getUserId())
				.set(UserBankCard::getStatus, userRealAuth.getStatus())
				.set(UserBankCard::getRemark, userRealAuth.getRemark())
				.set(UserBankCard::getOperator, userRealAuth.getOperator())
				.set(UserBankCard::getReviewTime, userRealAuth.getReviewTime());
			userBankCardService.update(wrapper);
		}
		// 发送实名认证通知
		sendRealAuthNotice(userRealAuth.getUserId(), userRealAuth.getStatus(), userRealAuth.getRemark());
		return R.status(update);
	}

	@Override
	public List<UserRealAuthExcelVo> exportUserRealAuth(UserRealAuthDTO userRealAuth) {
		QueryWrapper<UserRealAuth> userRealAuthQueryWrapper = getUserRealAuthQueryWrapper(userRealAuth);
		List<UserRealAuthExcelVo> list = baseMapper.exportUserRealAuth(userRealAuthQueryWrapper);
		List<Dict> userRealAuthStatus = DictCache.getList("user_real_auth_status");
		List<Dict> userRealAuthType = DictCache.getList("user_real_auth_type");
		Map<String, String> statusMap = userRealAuthStatus.stream().collect(Collectors.toMap(e -> e.getDictKey(), e -> e.getDictValue()));
		Map<String, String> typeMap = userRealAuthType.stream().collect(Collectors.toMap(e -> e.getDictKey(), e -> e.getDictValue()));
		list.forEach(item -> {
			item.setStatus(statusMap.get(item.getStatus()));
			item.setType(typeMap.get(item.getType()));
		});
		return list;
	}

	/**
	 * 发送实名认证通知
	 *
	 * @param userId
	 * @param status
	 * @param failureReason
	 */
	private void sendRealAuthNotice(Long userId, Integer status, String failureReason) {
		asyncTaskExecutor.execute(() -> {
			userBankCardClient.sendUserBankCardNotice(userId, status, IMConstants.MSG_TYPE_REAL_AUTH, failureReason);
		});
	}
}
