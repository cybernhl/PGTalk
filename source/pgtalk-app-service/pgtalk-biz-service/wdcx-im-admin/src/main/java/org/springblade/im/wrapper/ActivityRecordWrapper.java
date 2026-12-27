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
package org.springblade.im.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.im.activity.entity.ActivityRecord;
import org.springblade.im.activity.vo.ActivityRecordVO;
import java.util.Objects;

/**
 * 活动抽奖记录包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2020-04-27
 */
public class ActivityRecordWrapper extends BaseEntityWrapper<ActivityRecord, ActivityRecordVO>  {

	public static ActivityRecordWrapper build() {
		return new ActivityRecordWrapper();
 	}

	@Override
	public ActivityRecordVO entityVO(ActivityRecord activityRecord) {
		ActivityRecordVO activityRecordVO = Objects.requireNonNull(BeanUtil.copy(activityRecord, ActivityRecordVO.class));

		//User createUser = UserCache.getUser(activityRecord.getCreateUser());
		//User updateUser = UserCache.getUser(activityRecord.getUpdateUser());
		//activityRecordVO.setCreateUserName(createUser.getName());
		//activityRecordVO.setUpdateUserName(updateUser.getName());

		return activityRecordVO;
	}

}
