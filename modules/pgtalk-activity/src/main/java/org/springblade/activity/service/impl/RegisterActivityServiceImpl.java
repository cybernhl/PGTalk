package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springblade.activity.service.RegisterActivityRecordService;
import org.springblade.activity.service.RegisterActivityService;
import org.springblade.activity.utils.MessageFactory;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RegisterActivity;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.IRechargeClient;
import org.springblade.im.mapper.RegisterActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 注册活动 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Slf4j
@Service
public class RegisterActivityServiceImpl extends ServiceImpl<RegisterActivityMapper, RegisterActivity> implements RegisterActivityService {

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private RegisterActivityRecordService registerActivityRecordService;

	@Autowired
	private IRechargeClient rechargeClient;

	@Autowired
	private IAppUserClient appUserClient;

	@Autowired
	private MessageFactory msgFactory;

	@Autowired
	private ProducerManger producerManger;

	/**
	 * 最近启用的活动
	 *
	 * @author Tyd
	 * @date 2020/4/22 9:41
	 */
	public List<RegisterActivity> getRegisterActivity(Long recommendId, Integer paramsActivityType, Integer specificConditions) {
		return baseMapper.selectRegisterActivity(recommendId, paramsActivityType, specificConditions);
	}

	@Override
	@GlobalTransactional
	public void processRegisterActivity(ImUser user, Integer paramsActivityType, Integer specificConditions) {
		Long userId = user.getId();
		String mobile = user.getMobile();
		Long recommendId = Func.isEmpty(user.getRecommandUserId()) ? 0L : user.getRecommandUserId();
		String prefix = "+886";
		if (!StringUtils.startsWith(mobile, prefix)) {
			log.info("推荐人:{}, 领取人:{},非台灣用戶無法領取注册赠送", recommendId, userId);
			return;
		}
		Boolean isDelete = appUserClient.isExistDelete(mobile).getData();
		if (isDelete) {
			//手機已經注冊了，但是賬號刪除了
			log.info("手機號:{}已經注冊過賬號了", mobile);
			return;
		}
		List<RegisterActivity> list = getRegisterActivity(recommendId, paramsActivityType, specificConditions);
		if (list.size() == 0) {
			log.info("=====用户:{}没有满足条件的活动不赠送====", userId);
			return;
		}
		for (RegisterActivity registerActivity : list) {
			log.info("=====用户:{}, 开始处理活动:{}====", userId, registerActivity.getName());
			Integer specific = registerActivity.getSpecificConditions();
			// 特殊条件
			if (specific == 1) {
				String[] split = StringUtils.split(registerActivity.getSpecificConditionsDesc(), ",");
				boolean contains = ArrayUtils.contains(split, recommendId.toString());
				if (!contains) {
					continue;
				}
			}
			//獲取貨幣贈送類型
			BigDecimal amount = registerActivity.getAmount();
			// 活动类型: 1: 赠送给注册用户 2. 赠送给邀请人
			// 判断是否已经推荐过了
			boolean hasRecommend = registerActivityRecordService.hasRecommend(recommendId, userId, registerActivity.getId());
			if (hasRecommend) {
				// 已经领取过奖励了
				log.info("用戶：{}, 推薦人：{}，活動：{}已經領取過不繼續領取", userId, recommendId,registerActivity.getName());
				continue;
			}
			if (registerActivity.getActivityType() == 1) {
				log.info("推荐人:{}开始发放注册赠送, 领取人:{},领取金额:{}", recommendId, userId, amount);
				buildRecommendNewUserReward(userId, recommendId, amount, registerActivity, MoneyTypeEnum.注册赠送);
				ImMessage msg = msgFactory.registerActivityNotice(user, registerActivity.getName(), amount, registerActivity.getGiftType());
				producerManger.sendForwardAndStoreMsg(msg, userId);
			} else if (registerActivity.getActivityType() == 2) {
				processInvitationRebates(userId, recommendId, registerActivity, amount, amount);
			}

		}
	}

	/**
	 * 處理邀請返利
	 * @param userId
	 * @param recommendId
	 * @param registerActivity
	 * @param amount
	 * @param userAmount
	 */
	private void processInvitationRebates(Long userId, Long recommendId, RegisterActivity registerActivity, BigDecimal amount, BigDecimal userAmount) {
		if (recommendId == 0) {
			return;
		}
		boolean condition = true;
		BigDecimal minUserRecharge = registerActivity.getMinUserRecharge() != null ? registerActivity.getMinUserRecharge() : BigDecimal.ZERO;
		BigDecimal minRecommendRecharge = registerActivity.getMinRecommendRecharge() != null ? registerActivity.getMinRecommendRecharge() : BigDecimal.ZERO;

		if (minUserRecharge.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal userRecharge = rechargeClient.sumRechargePgTotal(userId, registerActivity.getStartTime().getTime(), registerActivity.getEndTime().getTime()).getData();
			userRecharge = userRecharge == null ? BigDecimal.ZERO : userRecharge;
			if (userRecharge.compareTo(minUserRecharge) < 0) {
				log.info("用戶：{}充值金額不滿足條件，{}，{}", recommendId, userRecharge, minUserRecharge);
				condition = false;
			}
		}
		if (minRecommendRecharge.compareTo(BigDecimal.ZERO) > 0 && condition) {
			BigDecimal recommendRecharge = rechargeClient.sumRechargePgTotal(recommendId, null, null).getData();
			recommendRecharge = recommendRecharge == null ? BigDecimal.ZERO : recommendRecharge;
			if (recommendRecharge.compareTo(minRecommendRecharge) < 0) {
				log.info("推薦人：{}充值金額不滿足條件，{}，{}", recommendId, recommendRecharge, minRecommendRecharge);
				condition = false;
			}
		}
		if (!condition) {
			return;
		}
		BigDecimal maxAmount = registerActivity.getMaxAmount();
		if (maxAmount.compareTo(BigDecimal.ZERO) > 0) {
			BigDecimal userTotalAmount = registerActivityRecordService.getTotalBackAmount(registerActivity.getId(), recommendId);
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
		} else {
			userAmount = BigDecimal.ZERO;
		}
		if (userAmount.compareTo(BigDecimal.ZERO) > 0) {
			log.info("注册用户：{}注册成功, 推荐人:{},领取金额:{}", userId, recommendId, userAmount);
			buildRecommendNewUserReward(recommendId, userId, userAmount, registerActivity, MoneyTypeEnum.邀请返利);
		} else {
			log.info("注册用户：{}注册成功, 推荐人:{}，领取金额上限,最大领取金额:{}", userId, recommendId, maxAmount);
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
