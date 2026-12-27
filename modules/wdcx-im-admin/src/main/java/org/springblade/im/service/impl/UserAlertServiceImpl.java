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

import org.springblade.im.user.entity.UserAlert;
import org.springblade.im.user.vo.UserAlertVO;
import org.springblade.im.mapper.UserAlertMapper;
import org.springblade.im.service.IUserAlertService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 用户定时消息提醒 服务实现类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Service
public class UserAlertServiceImpl extends ServiceImpl<UserAlertMapper, UserAlert> implements IUserAlertService {

	@Override
	public IPage<UserAlertVO> selectUserAlertPage(IPage<UserAlertVO> page, UserAlertVO userAlert) {
		return page.setRecords(baseMapper.selectUserAlertPage(page, userAlert));
	}

}
