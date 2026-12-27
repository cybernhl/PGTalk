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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.friend.entity.FriendRecommend;
import org.springblade.im.friend.entity.FriendRecommendActivity;
import org.springblade.im.model.dto.FriendRecommendActivityDTO;
import org.springblade.im.service.IFriendRecommendService;
import org.springblade.im.service.IUserService;
import org.springblade.im.friend.vo.FriendRecommendActivityVO;
import org.springblade.im.mapper.FriendRecommendActivityMapper;
import org.springblade.im.service.IFriendRecommendActivityService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 推荐好友活动 服务实现类
 *
 * @author BladeX
 * @since 2020-12-18
 */
@Service
public class FriendRecommendActivityServiceImpl extends ServiceImpl<FriendRecommendActivityMapper, FriendRecommendActivity> implements IFriendRecommendActivityService {

	@Autowired
	private IFriendRecommendService friendRecommendService;

	@Autowired
	private IUserService userService;

	@Override
	public IPage<FriendRecommendActivityVO> selectFriendRecommendActivityPage(IPage<FriendRecommendActivityVO> page, FriendRecommendActivityVO friendRecommendActivity) {
		return page.setRecords(baseMapper.selectFriendRecommendActivityPage(page, friendRecommendActivity));
	}

	/**
	 * 保存或編輯活動
	 *
	 * @author Tyd
	 * @date 2020/4/30 16:33
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submit(FriendRecommendActivityDTO activity) {
		if (StringUtil.isBlank(activity.getDefaultBoy()) && StringUtil.isBlank(activity.getDefaultGirl())) {
			return R.status(false);
		}
		String defaultBoy = activity.getDefaultBoy();
		String defaultGirl = activity.getDefaultGirl();
		String[] boyArray = defaultBoy.split(",");
		String[] girlArray = defaultGirl.split(",");

		Set<String> friendList = new HashSet<>();
		List<String> boyList = Arrays.asList(boyArray);
		List<String> girlList = Arrays.asList(girlArray);
		friendList.addAll(boyList);
		friendList.addAll(girlList);

		for (String str : friendList) {
			ImUser user = new ImUser();
			user.setId(Long.parseLong(str));
			user = userService.getOne(new QueryWrapper<>(user));
			if (user == null) {
				return R.fail("用户不存在：" + str);
			}
		}
		boolean isUpdate = false;
		if (activity.getId() != null) {
			isUpdate = true;
		} else {
			activity.setCreateTime(LocalDateTime.now());
		}
		activity.setUpdateTime(LocalDateTime.now());
		activity.setOperator(AuthUtil.getNickName());
		boolean save = saveOrUpdate(activity);
		if (save) {
			if (isUpdate) {
				FriendRecommend friendRecommend = new FriendRecommend();
				friendRecommend.setActivityId(activity.getId());
				friendRecommendService.remove(new QueryWrapper<>(friendRecommend));
			}
			Long activityId = activity.getId();
			if (friendList.size() > 0) {
				List<FriendRecommend> friendRecommends = new ArrayList<>();
				for (String str : friendList) {
					FriendRecommend friendRecommend = new FriendRecommend();
					friendRecommend.setFriendId(Long.parseLong(str));
					friendRecommend.setActivityId(activityId);
					friendRecommends.add(friendRecommend);
				}
				save = friendRecommendService.saveBatch(friendRecommends);
			}
		}
		return R.status(save);
	}

}
