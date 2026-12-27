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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.undertow.util.Transfer;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.dto.PopularizeActivityDTO;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.vo.PopularizeActivityVO;
import org.springblade.im.mapper.PopularizeActivityMapper;
import org.springblade.im.service.IPopularizeActivityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.service.IUserService;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.transaction.annotation.Transactional;

/**
 * 铁粉计划活动 服务实现类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Service
public class PopularizeActivityServiceImpl extends ServiceImpl<PopularizeActivityMapper, PopularizeActivity> implements IPopularizeActivityService {

	@Autowired
	private IUserService userService;

	@Override
	public IPage<PopularizeActivityVO> selectPopularizeActivityPage(IPage<PopularizeActivityVO> page, PopularizeActivityVO popularizeActivity) {
		return page.setRecords(baseMapper.selectPopularizeActivityPage(page, popularizeActivity));
	}

	@Override
	public PopularizeActivity getPopularizeActivity() {
		QueryWrapper<PopularizeActivity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", IsEnable.enabled.getCode());
		return getOne(queryWrapper);
	}


	/**
	 * 保存或修改提交
	 *
	 * @param activity
	 * @return
	 */
	@Override
	public R submit(PopularizeActivityDTO activity) {
		if (activity.getPopGroupLordId() != null) {
			ImUser id = userService.getById(activity.getPopGroupLordId());
			if (id != null) {
				PopularizeActivity popularizeActivity = new PopularizeActivity();
				popularizeActivity.setId(activity.getId());
				popularizeActivity.setBanner(activity.getBanner());
				popularizeActivity.setCreateTime(activity.getCreateTime());
				popularizeActivity.setUpdateTime(activity.getUpdateTime());
				popularizeActivity.setReward(activity.getReward());
				popularizeActivity.setFullCondition(activity.getFullCondition());
				popularizeActivity.setIntroduction(activity.getIntroduction());
				popularizeActivity.setStatus(activity.getStatus());
				popularizeActivity.setOuterBannerStatus(activity.getOuterBannerStatus());
				popularizeActivity.setOperator(activity.getOperator());
				popularizeActivity.setPopUpsImage(activity.getPopUpsImage());
				popularizeActivity.setPopGroupLordId(activity.getPopGroupLordId());
				popularizeActivity.setPopGroupId(activity.getPopGroupId());
				popularizeActivity.setPopHeadUrl(activity.getPopHeadUrl());
				popularizeActivity.setPopName(activity.getPopName());
				this.saveOrUpdate(popularizeActivity);
			} else {
				return R.fail("id不存在");
			}
			return R.data(activity);
		}
		return R.data(saveOrUpdate(activity));
	}
}
