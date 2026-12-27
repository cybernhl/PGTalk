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
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.activity.entity.RegisterActivity;
import org.springblade.im.activity.vo.RegisterActivityVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 注册活动 服务类
 *
 * @author BladeX
 * @since 2020-09-18
 */
public interface IRegisterActivityService extends IService<RegisterActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param registerActivity
	 * @return
	 */
	IPage<RegisterActivityVO> selectRegisterActivityPage(IPage<RegisterActivityVO> page, RegisterActivityVO registerActivity);

	@RedisLock(value = "ActivityCompensation:", param = "#activityId")
	R activityCompensation(Long activityId, List<Long> userIds);
}
