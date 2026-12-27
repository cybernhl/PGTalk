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
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.cache.TalkMoneyCacheManager;
import org.springblade.activity.model.dto.ChatAwardDTO;
import org.springblade.activity.model.vo.TalkMoneyVO;
import org.springblade.activity.service.IPopularizeActivityService;
import org.springblade.activity.service.ITalkMoneyActivityRandomAwardService;
import org.springblade.activity.service.ITalkMoneyActivityRecordService;
import org.springblade.activity.service.ITalkMoneyActivityService;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.TalkMoneyActivity;
import org.springblade.im.activity.entity.TalkMoneyActivityRandomAward;
import org.springblade.im.activity.entity.TalkMoneyActivityRecord;
import org.springblade.im.activity.enums.StatusEnum;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.ActivityType;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.TalkMoneyActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.ISendNoticeClient;
import org.springblade.mongo.model.document.MessageObject;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * TalkMoney活动 服务实现类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Slf4j
@Service
public class TalkMoneyActivityServiceImpl extends ServiceImpl<TalkMoneyActivityMapper, TalkMoneyActivity> implements ITalkMoneyActivityService {

	@Autowired
	private ITalkMoneyActivityRecordService talkMoneyActivityRecordService;

	@Autowired
	private ITalkMoneyActivityRandomAwardService talkMoneyActivityRandomAwardService;

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private TalkMoneyCacheManager talkMoneyCacheManager;

	@Autowired
	private ISendNoticeClient sendNoticeClient;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private IPopularizeActivityService popularizeActivityService;

	@Override
	public TalkMoneyActivity getTalkMoneyActivity(Integer activityType) {
		return this.lambdaQuery().eq(TalkMoneyActivity::getActivityType, activityType).eq(TalkMoneyActivity::getStatus, IsEnable.enabled.getCode()).one();
	}

	@Override
	@GlobalTransactional
	@RedisLock(value = "TalkMoneyActivityLock:", param = "#userId")
	public void processingActivity(Long userId, Long associateUserId, Integer activityType) {

		TalkMoneyActivity talkMoneyActivity = getTalkMoneyActivity(activityType);
		if (Objects.isNull(talkMoneyActivity)) {
			return;
		}

		Result checkTalkMoneyActivity = checkTalkMoneyActivity(userId, associateUserId, talkMoneyActivity);
		if (!checkTalkMoneyActivity.isSuccess()) {
			return;
		}
		LocalDateTime now = LocalDateTime.now();

		// 获取当天是否上限
		BigDecimal dayMoneyLimit = new BigDecimal(Func.toStr(ParamCache.getValue(SysConfigEnum.TalkMoney活动每日获取上限.getCode()), "100"));
		BigDecimal dayMoney = calculateActivityAmount(userId, now, 1, false);
		if (dayMoney.compareTo(dayMoneyLimit) >= 0) {
			log.info("用户:{},获取奖励已达日上限");
			talkMoneyCacheManager.setActivityLimit(userId);
			return;
		}

		// 获取当月是否上限
		BigDecimal monthMoneyLimit = new BigDecimal(Func.toStr(ParamCache.getValue(SysConfigEnum.TalkMoney活动每月获取上限.getCode()), "1000"));
		BigDecimal monthMoney = calculateActivityAmount(userId, now, 2, false);
		if (monthMoney.compareTo(monthMoneyLimit) >= 0) {
			log.info("用户:{},获取奖励已达月上限");
			talkMoneyCacheManager.setActivityLimit(userId);
			return;
		}

		// 获取奖励金额
		BigDecimal activityAward = getActivityAward(activityType, talkMoneyActivity.getActivityAward());
		if (Func.isEmpty(activityAward)) {
			log.error("随机奖励池错误==={}", userId);
			return;
		}

		String resultUser;
		if (ActivityType.isTalk(activityType)) {
			resultUser = associateUserId.toString();
		} else {
			// 插入缓存
			talkMoneyCacheManager.addActivityUser(userId, activityType, associateUserId);

			Set<String> activityList = talkMoneyCacheManager.getTalkMoneyActivityList(userId, activityType);

			int size = activityList.size();

			Integer activityCondition = talkMoneyActivity.getActivityCondition();

			if (activityCondition > size) {
				return;
			}
			resultUser = Func.join(new ArrayList<>(activityList));
		}

		// 计算最后发奖金额
		BigDecimal resultMoney = BigDecimal.ZERO;
		BigDecimal dayCurrent = MoneyFormatUtils.add(dayMoney, activityAward, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		BigDecimal monthCurrent = MoneyFormatUtils.add(monthMoney, activityAward, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		// 若是（当天已获奖励 + 当前奖励）<= 当天上限 并且 （当月已获奖励 + 当前奖励）<= 当月上限 则 奖励为当前奖励
		if (dayCurrent.compareTo(dayMoneyLimit) <= 0 && monthCurrent.compareTo(monthMoneyLimit) <= 0) {
			resultMoney = activityAward;
		}
		// 若是（当天已获奖励 + 当前奖励）> 当天上限 并且 （当月已获奖励 + 当前奖励）< 当月上限 则 奖励为 当天上限减去当天已获奖励 剩余为可获奖励
		if (dayCurrent.compareTo(dayMoneyLimit) > 0 && monthCurrent.compareTo(monthMoneyLimit) <= 0) {
			resultMoney = MoneyFormatUtils.sub(dayMoneyLimit, dayMoney, MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);
		}
		if (BigDecimal.ZERO.compareTo(resultMoney) >= 0) {
			return;
		}

		// 处理奖励
		processingRewards(userId, resultUser, StatusEnum.SUCCESS.getCode(), activityType, resultMoney);

		// 移除数据
		talkMoneyCacheManager.removeActivity(userId, activityType);

		if (ActivityType.isTalk(activityType)) {

			// 刷新奖励
			refreshReward(activityType);

			// 添加已领缓存
			talkMoneyCacheManager.addTalkMoneyChatRead(userId, associateUserId);
		}
	}

	/**
	 * 校验
	 * @param userId
	 * @param associateUserId
	 * @param talkMoneyActivity
	 * @return
	 */
	public Result checkTalkMoneyActivity(Long userId, Long associateUserId, TalkMoneyActivity talkMoneyActivity) {
		Boolean isEnableTalkMoneyActivity = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启TalkMoney活动.getCode()), true);
		if (!isEnableTalkMoneyActivity) {
			return Result.createFail(TipConstant.ERROR);
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		Date registerTime = new Date(user.getCreateTime());
		Date limitTime = DateUtils.parse(Func.toStr(ParamCache.getValue(SysConfigEnum.TalkMoney活动注册时间限定.getCode()), "2021-07-15"), DateUtil.DATE_FORMAT);
		if (registerTime.before(limitTime)) {
			log.info("用户:{}注册时间不满足,无法领取奖励", userId);
			return Result.createFail(TipConstant.ERROR);
		}
		Integer activityLimit = talkMoneyActivity.getActivityLimit();
		Integer activityType = talkMoneyActivity.getActivityType();
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime startTime = DateUtils.getStartTime(now);
		LocalDateTime endTime = DateUtils.getEndTime(now);
		if (ActivityType.isTalk(activityType)) {
			boolean existReceiveAward = talkMoneyActivityRecordService.isExistThatDayReceiveAward(userId, associateUserId, activityType, startTime, endTime);
			if (existReceiveAward) {
				return Result.status(false);
			}
		}
		if (ActivityType.Life关注.getCode() == activityType || ActivityType.站内交友.getCode() == activityType) {
			boolean existReceiveAward = talkMoneyActivityRecordService.isExistReceiveAward(userId, associateUserId, activityType);
			if (existReceiveAward) {
				return Result.status(false);
			}
		}
		// 校验当天是否达到最高次数
		Integer activityCount = talkMoneyActivityRecordService.sumPartakeActivityCount(userId, activityType, startTime, endTime);
		if (activityCount >= activityLimit) {
			log.info("用户:{}领取{}奖励已达上限", userId, activityType);
			if (ActivityType.isTalk(activityType)) {
				talkMoneyCacheManager.setActivityLimit(userId);
			}
			return Result.status(false);
		}
		return Result.status(true);
	}

	/**
	 * 获取奖励金额
	 * @param activityType
	 * @param amount
	 * @return
	 */
	private BigDecimal getActivityAward(Integer activityType, BigDecimal amount) {
		BigDecimal activityAward = null;
		if (ActivityType.isTalk(activityType)) {
			TalkMoneyActivityRandomAward award = talkMoneyActivityRandomAwardService.calculateActivityAward(activityType);
			if (Func.isNotEmpty(award)) {
				activityAward = award.getAwardAmount();
				// 扣除库存
				award.setRemainAmount(award.getRemainAmount() - 1);
				talkMoneyActivityRandomAwardService.updateById(award);
			}
		} else {
			activityAward = amount;
		}
		if (BigDecimal.ZERO.compareTo(activityAward) >= 0) {
			return null;
		}
		return activityAward;
	}

	/**
	 * 处理奖励
	 */
	private void processingRewards(Long userId, String associateUserId, Integer status, Integer activityType, BigDecimal activityAward) {


		R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, activityAward, ActivityType.getEnumByCode(activityType).getValue(), "", 1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.TalkMoney活动.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}

		Long transactionId = singleTransaction.getData();
		// 保存记录
		TalkMoneyActivityRecord talkMoneyActivityRecord = new TalkMoneyActivityRecord();
		talkMoneyActivityRecord.setUserId(userId);
		talkMoneyActivityRecord.setCompletionConditions(associateUserId);
		talkMoneyActivityRecord.setActivityType(activityType);
		talkMoneyActivityRecord.setActivityAward(activityAward);
		talkMoneyActivityRecord.setStatus(status);
		talkMoneyActivityRecord.setCreateTime(LocalDateTime.now());
		talkMoneyActivityRecord.setUpdateTime(LocalDateTime.now());
		talkMoneyActivityRecord.setAssociateId(transactionId);
		talkMoneyActivityRecordService.save(talkMoneyActivityRecord);

		log.info("用户:{}领取活动类型：{}, 获取奖励:{}", userId, activityType, activityAward);

		// 发送通知
		sendNoticeClient.sendTalkMoneyNotification(userId, activityType, activityAward);
	}

	/**
	 * 刷新奖励
	 * @param activityType
	 */
	@RedisLock(value = "RefreshRewardLock:", param = "#activityType")
	private void refreshReward(Integer activityType) {
		// 奖励没有了，重新刷新奖励
		Integer remaining = talkMoneyActivityRandomAwardService.numberOfAwardRemaining(activityType);
		if (remaining == 0) {
			talkMoneyActivityRandomAwardService.refreshReward(activityType);
		}
	}

	@Override
	public Result activityConfig() {
		PopularizeActivity popularizeActivity = popularizeActivityService.getPopularizeActivity(IsEnable.enabled.getCode());
		return Result.data(Kv.create()
			.set("isEnableTalkMoneyActivity", Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启TalkMoney活动.getCode()), true))
			.set("isEnablePopularizeActivity", Func.isNotEmpty(popularizeActivity)));
	}

	/**
	 * 初始化数据
	 * @param userId
	 */
	@Override
	public Result<TalkMoneyVO> getMain(Long userId) {
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime startTime = DateUtils.getStartTime(now);
		LocalDateTime endTime = DateUtils.getEndTime(now);
		TalkMoneyVO talkMoneyVO = new TalkMoneyVO();
		talkMoneyVO.setActivityList(baseMapper.selectTalkMoneyActivityMain(userId, DateUtils.formatDateTime(startTime), DateUtils.formatDateTime(endTime)));
		BigDecimal dayMoney = calculateActivityAmount(userId, now, 1, true);
		talkMoneyVO.setDayMoney(dayMoney);
		BigDecimal monthMoney = calculateActivityAmount(userId, now, 2, true);
		talkMoneyVO.setMonthMoney(monthMoney);
		talkMoneyVO.setTotalMoney(calculateActivityAmount(userId, null, 3, true));
		talkMoneyVO.setConsumerMoney(financeClient.sumConsumptionMoneyByMonth(userId).getData());
		talkMoneyVO.setAdvert(ParamCache.getValue(SysConfigEnum.TalkMoney广告位图片.getCode()));
		PopularizeActivity popularizeActivity = popularizeActivityService.getPopularizeActivity(IsEnable.enabled.getCode());
		if (Func.isNotEmpty(popularizeActivity) && IsEnable.isEnable(popularizeActivity.getOuterBannerStatus())) {
			talkMoneyVO.setPopularizeBanner(popularizeActivity.getOuterBanner());
		}
		return Result.createSuccessData(talkMoneyVO);
	}

	/**
	 * 计算活动金额
	 * @param userId
	 * @param now
	 * @param type 1 天 2 月 3 全部
	 * @return
	 */
	private BigDecimal calculateActivityAmount(Long userId, LocalDateTime now, Integer type, boolean hasConsume) {
		LocalDateTime startTime;
		LocalDateTime endTime;
		switch (type) {
			case 1:
				startTime = DateUtils.getStartTime(now);
				endTime = DateUtils.getEndTime(now);
				break;
			case 2:
				startTime = DateUtils.getStartTime(now.with(TemporalAdjusters.firstDayOfMonth()));
				endTime = DateUtils.getEndTime(now.with(TemporalAdjusters.lastDayOfMonth()));
				break;
			default:
				startTime = null;
				endTime = null;
		}
		return talkMoneyActivityRecordService.sumActivityMoney(userId, startTime, endTime, hasConsume);
	}

	@Override
	public Result activityPopUps(Long userId) {
		Boolean isEnableTalkMoneyActivity = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启TalkMoney活动.getCode()), true);
		String activityPopup = talkMoneyCacheManager.getActivityPopup(userId);
		boolean isPopup = isEnableTalkMoneyActivity && Func.isBlank(activityPopup);
		Map<Object, Object> map = Maps.newHashMap();
		map.put("imageUrl", ParamCache.getValue(SysConfigEnum.TalkMoney活动弹窗图片.getCode()));
		map.put("popUps", isPopup);
		if (isPopup) {
			talkMoneyCacheManager.setActivityPopup(userId);
		}
		return Result.createSuccessData(map);
	}

	/**
	 * 聊天奖励
	 * @param chatAwardDTO
	 */
	@Override
	@GlobalTransactional
	public Result chatAward(Long userId, ChatAwardDTO chatAwardDTO) {
		Long friendId = chatAwardDTO.getFriendId();
		String msgId = chatAwardDTO.getMsgId();
		if (Func.isEmpty(friendId) || userId.equals(friendId) || friendId == IMConstants.ROBOT_ID || friendId == IMConstants.OFFICIAL_ID) {
			return Result.createFail(TipConstant.ERROR);
		}

		Boolean isEnableTalkMoneyActivity = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启TalkMoney活动.getCode()), true);
		if (!isEnableTalkMoneyActivity) {
			return Result.createFail(TipConstant.ERROR);
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		Date registerTime = new Date(user.getCreateTime());
		Date limitTime = DateUtils.parse(Func.toStr(ParamCache.getValue(SysConfigEnum.TalkMoney活动注册时间限定.getCode()), "2021-07-15"), DateUtil.DATE_FORMAT);
		if (registerTime.before(limitTime)) {
			log.info("用户:{}注册时间不满足,无法领取奖励", userId);
			return Result.createSimpleSuccess(603, TipConstant.SUCCESS);
		}
		String activityLimit = talkMoneyCacheManager.getActivityLimit(userId);
		if (Func.isNotBlank(activityLimit)) {
			log.info("用户:{}领取奖励已达上限", userId);
			return Result.createSimpleSuccess(603, TipConstant.SUCCESS);
		}
		Set<String> talkMoneyChatReadList = talkMoneyCacheManager.getTalkMoneyChatReadList(userId);
		if (talkMoneyChatReadList.contains(friendId.toString())) {
			log.info("用户:{}, 好友:{}已领取奖励", userId, friendId);
			return Result.createSimpleSuccess(604, TipConstant.SUCCESS);
		}
		ImUser friendUser = PGTalkUserCache.getImUser(friendId);
		if (Func.isEmpty(friendUser) || Func.isEmpty(friendUser.getId())) {
			return Result.createFail(TipConstant.ERROR);
		}
		long startTime = System.currentTimeMillis();
		Query query;
		if (Func.isBlank(msgId)) {
			Pageable pageable = PageRequest.of(0, 1, Sort.Direction.DESC, "sendTime");
			query = Query.query(Criteria.where("belongUserId").is(userId).and("fromId").is(friendId).and("destId").is(userId).and("fromType").is(IMConstants.MSG_FROM_P2P));
			query.with(pageable);
		} else {
			query = Query.query(Criteria.where("belongUserId").is(userId).and("fromId").is(friendId).and("destId").is(userId).and("fromType").is(IMConstants.MSG_FROM_P2P).and("msgId").is(msgId));
		}
		MessageObject messageObject = mongoTemplate.findOne(query, MessageObject.class);
		log.info("用户:{}, 好友:{},查询好友通讯奖励耗时====={}", userId, friendId, System.currentTimeMillis() - startTime);
		if (Func.isEmpty(messageObject)) {
			return Result.createFail(TipConstant.ERROR);
		}
		int activityType = ActivityType.好友通讯.getCode();
		TalkMoneyActivity talkMoneyActivity = this.getTalkMoneyActivity(activityType);
		if (Func.isNotEmpty(talkMoneyActivity)) {
			Long time = DateUtils.now().getTime();
			Date sendTime = DateUtils.plusMinutes(new Date(messageObject.getSendTime()), talkMoneyActivity.getActivityCondition().intValue());
			if (sendTime.getTime() > time) {
				processingActivity(userId, friendId, ActivityType.好友通讯.getCode());
			}
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}
}
