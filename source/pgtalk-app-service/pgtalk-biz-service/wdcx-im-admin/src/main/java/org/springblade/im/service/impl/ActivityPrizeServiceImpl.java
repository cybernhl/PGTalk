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

import org.springblade.im.activity.entity.ActivityPrize;
import org.springblade.im.activity.vo.ActivityPrizeVO;
import org.springblade.im.mapper.ActivityPrizeMapper;
import org.springblade.im.service.IActivityPrizeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 活动奖品 服务实现类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Service
public class ActivityPrizeServiceImpl extends ServiceImpl<ActivityPrizeMapper, ActivityPrize> implements IActivityPrizeService {

	@Override
	public IPage<ActivityPrizeVO> selectActivityPrizePage(IPage<ActivityPrizeVO> page, ActivityPrizeVO activityPrize) {
		return page.setRecords(baseMapper.selectActivityPrizePage(page, activityPrize));
	}

	@Override
	public List<ActivityPrize> getListByActivityId(Long activity) {
		return this.lambdaQuery().eq(ActivityPrize::getActivityId, activity).orderByAsc(ActivityPrize::getProbability).list();
	}
}
