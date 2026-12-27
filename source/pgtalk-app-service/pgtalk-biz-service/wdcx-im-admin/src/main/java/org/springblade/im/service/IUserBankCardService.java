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
import org.springblade.im.user.dto.UserBankCardDTO;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.vo.UserBankCardVO;

/**
 * 银行卡记录 服务类
 *
 * @author BladeX
 * @since 2020-11-02
 */
public interface IUserBankCardService extends IService<UserBankCard> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param userBankCard
	 * @return
	 */
	IPage<UserBankCardVO> selectUserBankCardPage(IPage<UserBankCardVO> page, UserBankCardDTO userBankCard);

	/**
	 * 審核
	 * @param userBankCard
	 * @return
	 */
	R review(UserBankCard userBankCard);
}
