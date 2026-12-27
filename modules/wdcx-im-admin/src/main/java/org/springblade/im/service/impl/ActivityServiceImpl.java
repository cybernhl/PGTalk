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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ActivityDTO;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.ActivityPrize;
import org.springblade.im.activity.entity.ActivityTime;
import org.springblade.im.activity.vo.ActivityVO;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.ActivityMapper;
import org.springblade.im.service.IActivityPrizeService;
import org.springblade.im.service.IActivityService;
import org.springblade.im.service.IActivityTimeService;
import org.springblade.im.wrapper.ActivityWrapper;
import org.springblade.system.cache.ParamCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 活动 服务实现类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Service
@AllArgsConstructor
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {

	private IActivityTimeService activityTimeService;

	private IActivityPrizeService activityPrizeService;

	private DtpExecutor asyncTaskExecutor;

	private BladeStringRedis bladeStringRedis;

	@Override
	public IPage<ActivityVO> selectActivityPage(IPage<ActivityVO> page, ActivityDTO activity) {

		QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.between(Func.isNotEmpty(activity.getSearchStartTime()) && Func.isNotEmpty(activity.getSearchEndTime()), Activity::getStartTime, activity.getSearchStartTime(), activity.getSearchEndTime())
			.eq(Func.isNotEmpty(activity.getId()), Activity::getId, activity.getId())
			.like(Func.isNotEmpty(activity.getTitle()), Activity::getTitle, activity.getTitle())
			.eq(Func.isNotEmpty(activity.getStatus()), Activity::getStatus, activity.getStatus())
			.eq(Func.isNotEmpty(activity.getActivityType()), Activity::getActivityType, activity.getActivityType())
			.orderByDesc(Activity::getCreateTime)
		;

		return page.setRecords(baseMapper.selectActivityPage(page, queryWrapper));
	}


	@Override
	public R<ActivityVO> detail(Activity activity) {

		Activity detail = this.getOne(Condition.getQueryWrapper(activity));

		if (Func.isEmpty(detail)) {
			return R.fail("活動不存在");
		}

		ActivityVO data = ActivityWrapper.build().entityVO(detail);

		List<ActivityTime> activityTimeList = activityTimeService.getListByActivityId(detail.getId());
		data.setActivityTimes(activityTimeList);

		List<ActivityPrize> activityPrizeList = activityPrizeService.getListByActivityId(detail.getId());
		data.setActivityPrizes(activityPrizeList);

		return R.data(data);
	}

	@Override
	public boolean checkExistOpenActivity(Long activityId) {
		Date now = DateUtils.now();
		return this.lambdaQuery().le(Activity::getStartTime, now)
			.ge(Activity::getEndTime, now)
			.eq(Activity::getStatus, IsEnable.enabled.getCode())
			.ne(Func.isNotEmpty(activityId), Activity::getId, activityId)
			.last("Limit 1").count() > 0;
	}

	/**
	 * 保存或編輯活動
	 *
	 * @author Tyd
	 * @date 2020/4/30 16:33
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public R submit(ActivityDTO activity) {
		if (IsEnable.enabled.getCode().equals(activity.getStatus())) {
			boolean checkExistOpenActivity = checkExistOpenActivity(activity.getId());
			if (checkExistOpenActivity) {
				return R.fail("無法同時開啟多個活動");
			}
		}
		boolean save = saveOrUpdate(activity);
		if (save) {
			Long activityId = activity.getId();
			List<ActivityTime> activityTimes = activity.getActivityTimes();
			if (!activityTimes.isEmpty() && activityTimes.size() > 0) {
				activityTimes.stream().forEach(item -> {
					item.setActivityId(activityId);
					boolean empty = Func.isEmpty(item.getId());
					activityTimeService.saveOrUpdate(item);
					addJob(activityId, item.getId(), item.getStartTime(), empty);
				});
			}
			List<ActivityPrize> activityPrizes = activity.getActivityPrizes();
			if (!activityPrizes.isEmpty() && activityPrizes.size() > 0) {
				activityPrizes.stream().forEach(item -> {
					if (Func.isEmpty(item.getId())) {
						if (item.getAmount() == 0) {
							item.setRemainNum(999999999);
						} else {
							item.setRemainNum(item.getAmount());
						}
						item.setActivityId(activityId);
					}
					activityPrizeService.saveOrUpdate(item);
				});
			}
		}
		return R.status(save);
	}

	/**
	 * 添加任务
	 *
	 * @author Tyd
	 * @date 2020/5/7 11:18
	 */
	private void addJob(Long activityId, Long activityTimeId, String time, boolean isAdd) {
		if (Func.isBlank(time)) {
			return;
		}
		asyncTaskExecutor.execute(() -> {
			String cron = "秒 分 时 * * ?";
			String[] split = Func.split(time, ":");
			cron = cron.replace("时", split[0]).replace("分", split[1]).replace("秒", split[2]);
			String action;
			if (isAdd) {
				action = "/add";
			} else {
				action = "/update";
			}
			String stringBuilder = activityId + "_" + activityTimeId;
			Map<String, Object> params = Maps.newHashMap();
			params.put("jobDesc", "活動推送");
			params.put("cronGen_display", cron);
			params.put("jobCron", cron);
			params.put("executorHandler", "activityPushJobHandler");
			params.put("executorParam", stringBuilder);
			requestJob(action, params);
		});
	}

	public void deleteJob(String activityId, String activityTimeId) {
		String stringBuilder = activityId + "_" + activityTimeId;
		Map<String, Object> params = Maps.newHashMap();
		params.put("executorHandler", "activityPushJobHandler");
		params.put("executorParam", stringBuilder);
		requestJob("/delete", params);
	}

	private void requestJob(String action, Map<String, Object> params) {
		String jobUrl = ParamCache.getValue(ParamConstant.JOB_TASK_URL);
		if (Func.isBlank(jobUrl)) {
			return;
		}
		HttpUtil.get(jobUrl.concat(action), params);
	}

	@Override
	@RedisLock(value = "SendActivityStartNoticeLock", param = "#params")
	public R sendActivityStartNotice(String params) {
		String[] split = Func.split(params, "_");
		String activityId = split[0];
		String activityTimeId = split[1];
		Activity activity = this.getById(activityId);
		Date now = DateUtils.now();
		if (!DateUtils.belongCalendar(now, activity.getStartTime(), activity.getEndTime())) {
			// 任务过期删除任务
			deleteJob(activityId, activityTimeId);
			return R.fail("活動已過期");
		}
		if (!IsEnable.isEnable(activity.getStatus())) {
			return R.fail("活動未啟用");
		}
		ActivityTime activityTime = activityTimeService.getById(activityTimeId);
		String startTime = activityTime.getStartTime();
		String endTime = activityTime.getEndTime();
		if (DateUtils.isInTime(startTime + "-" + endTime, now)) {
			bladeStringRedis.getRedisTemplate().convertAndSend(IMConstants.LOTTERY_ACTIVITY_NOTIFICATION, Func.toJson(activity));
			return R.success("推送成功");
		}
		return R.fail("活動尚未開始");
	}
}
