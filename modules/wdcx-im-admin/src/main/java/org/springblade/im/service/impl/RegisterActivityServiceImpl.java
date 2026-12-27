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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RegisterActivity;
import org.springblade.im.activity.vo.RegisterActivityVO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.RegisterActivityMapper;
import org.springblade.im.mq.producer.ProducerManger;
import org.springblade.im.mq.sender.FanoutSender;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.im.util.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 注册活动 服务实现类
 *
 * @author BladeX
 * @since 2020-09-18
 */
@AllArgsConstructor
@Slf4j
@Service
public class RegisterActivityServiceImpl extends ServiceImpl<RegisterActivityMapper, RegisterActivity> implements IRegisterActivityService {

	private IRegisterActivityRecordService registerActivityRecordService;

	private IRechargeRecordService rechargeRecordService;

	private IUserService userService;

	private DtpExecutor asyncTaskExecutor;

	private IFinanceClient financeClient;

	private IAppUserClient appUserClient;

	private MessageFactory msgFactory;

	private ProducerManger producerManger;


	@Override
	public IPage<RegisterActivityVO> selectRegisterActivityPage(IPage<RegisterActivityVO> page, RegisterActivityVO registerActivity) {
		return page.setRecords(baseMapper.selectRegisterActivityPage(page, registerActivity));
	}

	@Override
	@RedisLock(value = "ActivityCompensation:", param = "#activityId")
	@GlobalTransactional
	public R activityCompensation(Long activityId, List<Long> userIds) {
		RegisterActivity registerActivity = this.getById(activityId);
		if (Func.isNull(registerActivity)) {
			return R.fail("活動不存在");
		}
		List<ImUser> list = userService.lambdaQuery().in(ImUser::getId, userIds).list();
		for (ImUser user : list) {
			asyncTaskExecutor.submit(() -> {
				try {
					processingActivity(registerActivity, user, user.getRecommandUserId());
				} catch (Exception e) {
					log.error("处理活动补偿异常:" + e.getMessage(), e);
				}
			});
		}
		return R.success("成功");
	}

	/**
	 * 处理活动
	 *
	 * @param registerActivity
	 * @param user
	 * @param recommendId
	 */
	public void processingActivity(RegisterActivity registerActivity, ImUser user, Long recommendId) {
		if (Func.isNull(recommendId)) {
			recommendId = 0L;
		}
		Long userId = user.getId();
		log.info("=====用户:{}, 开始处理活动:{}====", userId, registerActivity.getName());
		Integer specific = registerActivity.getSpecificConditions();
		ImUser mobileByUser = userService.findMobileByUser(userId);
		String mobile = mobileByUser.getMobile();
		// 特殊条件
		if (specific == 1) {
			String[] split = StringUtils.split(registerActivity.getSpecificConditionsDesc(), ",");
			boolean contains = ArrayUtils.contains(split, recommendId.toString());
			if (!contains) {
				return;
			}
		}
		Integer activityType = registerActivity.getActivityType();
		BigDecimal amount = registerActivity.getAmount();
		// 活动类型: 1: 赠送给注册用户 2. 赠送给邀请人
		if (!StringUtils.startsWith(user.getMobile(), "+886")) {
			log.info("推荐人:{}, 领取人:{},非台灣用戶無法領取注册赠送", recommendId, userId);
			return;
		}
		// 判断是否已经推荐过了
		boolean hasRecommend = registerActivityRecordService.hasRecommend(recommendId,userId,registerActivity.getId());
		if (hasRecommend) {
			// 已经领取过奖励了
			return;
		}
		Boolean isExistDelete = appUserClient.isExistDelete(mobile).getData();
		if (isExistDelete) {
			//手機已經注冊了，但是賬號刪除了
			log.info("手機號:{}已經注冊過賬號了", mobile);
			return;
		}
		if (activityType == 1) {
			log.info("推荐人:{}开始发放注册赠送, 领取人:{},领取金额:{}", recommendId, userId, amount);
			buildRecommendNewUserReward(userId, recommendId, amount, registerActivity, MoneyTypeEnum.注册赠送);
			ImMessage msg = msgFactory.registerActivityNotice(user, registerActivity.getName(), amount, registerActivity.getGiftType());
			producerManger.sendForwardAndStoreMsg(msg, userId);
		} else if (activityType == 2) {
			// 处理邀请返利
			processingInvitationRebate(registerActivity, userId, recommendId);
		}
	}

	/**
	 * 处理邀请返利
	 * @param registerActivity
	 * @param userId
	 * @param recommendId
	 */
	public void processingInvitationRebate(RegisterActivity registerActivity, Long userId, Long recommendId) {
		// 推荐人不存在不处理
		if (Objects.isNull(recommendId) || recommendId == 0) {
			return;
		}
		BigDecimal amount = registerActivity.getAmount();
		BigDecimal userAmount = amount;
		boolean condition = true;
		BigDecimal minUserRecharge = registerActivity.getMinUserRecharge() != null ? registerActivity.getMinUserRecharge(): BigDecimal.ZERO;
		BigDecimal minRecommendRecharge = registerActivity.getMinRecommendRecharge() != null ? registerActivity.getMinRecommendRecharge(): BigDecimal.ZERO;
		if (minUserRecharge.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal userRecharge = rechargeRecordService.sumRechargePgTotal(userId,registerActivity.getStartTime().getTime(),registerActivity.getEndTime().getTime());
			userRecharge = userRecharge == null ? BigDecimal.ZERO: userRecharge;
			if (userRecharge.compareTo(minUserRecharge) < 0) {
				condition = false;
			}
		}
		if (minRecommendRecharge.compareTo(BigDecimal.ZERO) > 0 && condition) {
			BigDecimal recommendRecharge = rechargeRecordService.sumRechargePgTotal(recommendId,0L,0L);
			recommendRecharge = recommendRecharge == null ? BigDecimal.ZERO: recommendRecharge;
			if (recommendRecharge.compareTo(minRecommendRecharge) < 0) {
				condition = false;
			}
		}
		if (!condition) {
			return;
		}
		BigDecimal maxAmount = registerActivity.getMaxAmount();
		if (maxAmount.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal userTotalAmount = registerActivityRecordService.getTotalBackAmount(registerActivity.getId(),recommendId);
			// 用户过的返现小于最大返现
			if (maxAmount.compareTo(userTotalAmount) > 0) {
				// 剩余可获取返现
				BigDecimal remainAmount = maxAmount.subtract(userTotalAmount);
				if (remainAmount.compareTo(amount) < 0) {
					userAmount = remainAmount;
				}
			} else {
				userAmount = BigDecimal.ZERO;
			}
		}
		if (userAmount.compareTo(BigDecimal.ZERO) > 0) {
			log.info("注册用户：{}注册成功, 推荐人:{},领取金额:{}", userId, recommendId, userAmount);
			buildRecommendNewUserReward(recommendId, userId, userAmount, registerActivity, MoneyTypeEnum.邀请返利);
		} else {
			log.info("注册用户：{}注册成功, 推荐人:{}，领取金额上限,最大领取金额:{}", userId, recommendId,maxAmount);
		}
	}

	/**
	 * 新用戶贈送記錄流水
	 */
	public void buildRecommendNewUserReward(Long userId, Long recommendId, BigDecimal userAmount, RegisterActivity registerActivity, MoneyTypeEnum moneyType) {
		WalletAccountEnum walletAccount;
		//贈送貨幣類型
		switch (registerActivity.getGiftType()) {
			case 1:
				walletAccount = WalletAccountEnum.PT账户;
				break;
			case 2:
				walletAccount = WalletAccountEnum.钻石账户;
				break;
			default:
				walletAccount = WalletAccountEnum.普通账户;
		}
		R<Long> singleTransaction = financeClient.singleTransaction(userId, recommendId, userAmount, registerActivity.getName(), "", 1, walletAccount.getCode(), moneyType.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		String transactionId = singleTransaction.getData().toString();
		// 保存赠送记录
		registerActivityRecordService.saveRegisterActivityRecord(registerActivity.getId(), userId, recommendId, userAmount, transactionId, registerActivity.getActivityType(), registerActivity.getGiftType());
		log.info("=====用户:{}, 推荐人:{}执行{}程序结束====", userId, recommendId, moneyType.getValue());
	}
}
