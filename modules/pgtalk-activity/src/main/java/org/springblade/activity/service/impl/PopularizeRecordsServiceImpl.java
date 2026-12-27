package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.IPopularizeActivityService;
import org.springblade.activity.service.PopularizeRecordsService;
import org.springblade.activity.service.PopularizeUserService;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.PopularizeRecords;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.PopularizeRecordsMapper;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/06/02 15:45
 */
@Service
public class PopularizeRecordsServiceImpl extends ServiceImpl<PopularizeRecordsMapper, PopularizeRecords> implements PopularizeRecordsService {

	@Autowired
	private IPopularizeActivityService popularizeActivityService;
	@Autowired
	private PopularizeUserService popularizeUserService;
	@Autowired
	private IAppUserClient appUserClient;

	@Override
	public PopularizeRecords getRecords(Long popularizeUserId, Long userId) {
		PopularizeRecords records = new PopularizeRecords();
		records.setPopularizeUserId(popularizeUserId);
		records.setUserId(userId);
		return getOne(new QueryWrapper<>(records));
	}

	@Transactional
	@RedisLock(value = "CreatePopularizeRecords:", param = "#popularizeUserId")
	@Override
	public Boolean createRecords(Long popularizeUserId, Long userId) {
		PopularizeActivity popularizeActivity = popularizeActivityService.getPopularizeActivity(null);
		if (popularizeActivity == null) {
			return true;
		}
		PopularizeUser popularizeUser = popularizeUserService.getPopularizeUser(popularizeUserId);
		if (popularizeUser == null || popularizeUser.getStatus() == 0) {
			return true;
		}
		PopularizeRecords popularizeRecords = getRecords(popularizeUserId, userId);
		if (popularizeRecords != null) {
			return true;
		}
		//判斷用戶是否是刪除過賬號的
		Boolean aBoolean = appUserClient.getUserPhone(userId).getData();
		if (aBoolean) {
			//手機已經注冊了，但是賬號刪除了
			log.error("用戶的手機號碼已經注冊過了");
			return false;
		} else {
			// 1. 创建记录
			popularizeRecords = new PopularizeRecords();
			popularizeRecords.setUserId(userId);
			popularizeRecords.setPopularizeUserId(popularizeUserId);
			popularizeRecords.setCreateTime(LocalDateTime.now());
			popularizeRecords.setUpdateTime(LocalDateTime.now());
			boolean success = save(popularizeRecords);
			if (!success) {
				return false;
			}
			// 2. 更新推广人数
			PopularizeUser user = new PopularizeUser();
			user.setId(popularizeUser.getId());
			user.setPopularizeCount(popularizeUser.getPopularizeCount() + 1);
			return popularizeUserService.updateById(user);
		}
	}

	@Override
	public List<Long> getPopularizeUserList(Long popularizeUserId) {
		QueryWrapper<PopularizeRecords> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("user_id").eq("popularize_user_id", popularizeUserId);
		List<PopularizeRecords> list = list(queryWrapper);
		List<Long> userList = new ArrayList<>();
		list.forEach(records -> {
			userList.add(records.getUserId());
		});
		return userList;
	}

	@Override
	public int getTotalRecordsCount() {
		PopularizeRecords records = new PopularizeRecords();
		records.setIsDeleted(0);
		QueryWrapper<PopularizeRecords> wrapper = new QueryWrapper<>(records);
		return count(wrapper);
	}

	@Override
	public int getMonthRecordsCount(long userId) {
		LocalDateTime dateTime = LocalDateTime.now();
		// 月初
		LocalDateTime firstDay = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth()));
		// 月末
		LocalDateTime lastDay = LocalDateTime.of(dateTime.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate(), LocalTime.MAX);
		return this.lambdaQuery()
			.eq(PopularizeRecords::getPopularizeUserId, userId)
			.between(PopularizeRecords::getCreateTime, DateUtils.formatDateTime(firstDay), DateUtils.formatDateTime(lastDay))
			.eq(PopularizeRecords::getIsDeleted, YesNoEnum.否.getCode()).count();
	}
}
