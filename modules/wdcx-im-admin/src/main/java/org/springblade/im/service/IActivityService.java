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

import org.springblade.core.tool.api.R;
import org.springblade.im.activity.dto.ActivityDTO;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.vo.ActivityVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 活动 服务类
 *
 * @author BladeX
 * @since 2020-04-27
 */
public interface IActivityService extends IService<Activity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param activity
	 * @return
	 */
	IPage<ActivityVO> selectActivityPage(IPage<ActivityVO> page, ActivityDTO activity);

	/**
	 * 活動詳情
	 *
	 * @author Tyd
	 * @date 2020/4/30 16:18
	 */
	R<ActivityVO> detail(Activity activity);

	boolean checkExistOpenActivity(Long activityId);

	/**
	 * 保存或修改
	 * @param activity
	 * @return
	 */
	R submit(ActivityDTO activity);

	R sendActivityStartNotice(String params);
}
