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

import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.RecommendUserVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 名人堂 服务类
 *
 * @author BladeX
 * @since 2021-04-15
 */
public interface IRecommendUserService extends IService<RecommendUser> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param recommendUser
	 * @return
	 */
	IPage<RecommendUserVO> selectRecommendUserPage(IPage<RecommendUserVO> page, RecommendUserVO recommendUser);

	RecommendUserVO selectRecommendUserOne(RecommendUserVO recommendUser);

	boolean saveUser(RecommendUser recommendUser);

	boolean saveOrUpdateUser(RecommendUser recommendUser);
}
