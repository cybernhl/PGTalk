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

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.activity.dto.PopularizeUserDTO;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.activity.vo.PopularizeUserVO;

import java.math.BigDecimal;
import java.util.List;

/**
 *  服务类
 *
 * @author BladeX
 * @since 2021-06-02
 */
public interface IPopularizeUserService extends IService<PopularizeUser> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param popularizeUser
	 * @return
	 */
	IPage<PopularizeUserVO> selectPopularizeUserPage(IPage<PopularizeUserVO> page, PopularizeUserDTO popularizeUser);

	/**
	 * 获取有推荐用户并且启用的推广账号
	 * @return PopularizeUser
	 */
    List<PopularizeUser> getHasRecommendUserPopularizeUserList();

	/**
	 * 累计奖励金额
	 * @param userId
	 * @param rewardMoney
	 * @return
	 */
	boolean updatePopularizeMoney(Long userId, BigDecimal rewardMoney);

	PopularizeUser getPopularizeUser(Long userId);

	/**
	 *  新增推廣員
	 * @param popularizeUser
	 * @return
	 */
	boolean savePopularUser(PopularizeUser popularizeUser);

	boolean updatePopularUser(PopularizeUser popularizeUser);
}
