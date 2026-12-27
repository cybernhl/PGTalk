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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.IPopularizeActivityService;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.mapper.PopularizeActivityMapper;
import org.springframework.stereotype.Service;

/**
 * 铁粉计划活动 服务实现类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Service
public class PopularizeActivityServiceImpl extends ServiceImpl<PopularizeActivityMapper, PopularizeActivity> implements IPopularizeActivityService {

	@Override
	public PopularizeActivity getPopularizeActivity(Integer status) {
		return this.lambdaQuery().eq(Func.isNotEmpty(status), PopularizeActivity::getStatus, status).one();
	}
}
