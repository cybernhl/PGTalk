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
import org.apache.commons.lang.StringUtils;
import org.springblade.common.utils.PasswordUtil;
import org.springblade.im.user.entity.UserPay;
import org.springblade.im.mapper.UserPayMapper;
import org.springblade.im.service.IUserPayService;
import org.springblade.im.user.vo.UserPayVO;
import org.springframework.stereotype.Service;

/**
 * 用户支付密码 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Service
public class UserPayServiceImpl extends ServiceImpl<UserPayMapper, UserPay> implements IUserPayService {

	@Override
	public IPage<UserPayVO> selectUserPayPage(IPage<UserPayVO> page, UserPayVO userPay) {
		return page.setRecords(baseMapper.selectUserPayPage(page, userPay));
	}

	public UserPay getPayPasswordByUserId(Long userId) {
		return this.lambdaQuery().eq(UserPay::getUserId, userId).one();
	}

	@Override
	public boolean validatePayPwd(long userId, String pwd) {

		UserPay userPay = getPayPasswordByUserId(userId);

		String salt = userPay.getSalt();

		if (StringUtils.isBlank(salt)) {
			return false;
		}

		if (PasswordUtil.check(PasswordUtil.toMd5(pwd), userPay.getPayPwd(), salt)) {
			return true;
		}

		return false;
	}

	@Override
	public void generatePayPwd(long userId, String pwd) {
		String salt = PasswordUtil.getSalt();
		UserPay userPay = new UserPay();
		userPay.setUserId(userId);
		userPay.setPayPwd(PasswordUtil.encrypt(pwd, salt));
		userPay.setOldPwd("");
		userPay.setCreateTime(System.currentTimeMillis());
		userPay.setUpdateTime(System.currentTimeMillis());
		userPay.setSalt(salt);
		this.save(userPay);
	}
}
