package org.springblade.im.service.impl;

import lombok.AllArgsConstructor;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.ThirdType;
import org.springblade.im.common.CountType;
import org.springblade.im.model.vo.IndexStatisticsVO;
import org.springblade.im.service.*;
import org.springblade.im.user.vo.UserStatisticsVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.*;

/**
 * @author Tyd
 * @date 2020/07/10 11:01
 */
@Service
@AllArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

	private IWalletService walletService;

	private IRechargeRecordService rechargeRecordService;

	private IWithdrawService withdrawService;

	private IUserService userService;

	private IBusinessService businessService;

	private BladeRedis bladeRedis;

	private IWalletHistoryService walletHistoryService;

	private ExecutorService asyncTaskExecutor;

	private IUserStatisticsService userLoginCountService;

	@Override
	public IndexStatisticsVO statistics() throws ExecutionException, InterruptedException {
		Future<IndexStatisticsVO> future = asyncTaskExecutor.submit(new Callable<IndexStatisticsVO>() {
			@Override
			public IndexStatisticsVO call() {
				IndexStatisticsVO statisticsVO = new IndexStatisticsVO();
				statisticsVO.setPgpTotal(walletService.sumPlatformTotal());
				statisticsVO.setWithdrawSuccessTotal(withdrawService.sumWithdrawSuccessTotal(2));
				statisticsVO.setWithdrawVerifyTotal(withdrawService.sumWithdrawVerifyTotal());
				statisticsVO.setRemitMoneyTotal(rechargeRecordService.sumJzRechargeTotal(ThirdType.HK.getCode()));
				statisticsVO.setRemitMoneyGiveTotal(rechargeRecordService.sumJzRechargeTotal(ThirdType.ZS.getCode()));
				statisticsVO.setJzRechargeTotal(rechargeRecordService.sumJzRechargeTotal(ThirdType.JZ.getCode()));
				statisticsVO.setLotteryTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.活动红包.getCode()));
				statisticsVO.setSystemAddMoneyTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.系统加点.getCode()));
				statisticsVO.setSystemSubMoneyTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.系统扣点.getCode()));
				statisticsVO.setBuyActivityCountTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.购买抽奖次数.getCode()));
				statisticsVO.setPositionRebateTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.持仓返利.getCode()));
				statisticsVO.setRegistrationGiftTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.注册赠送.getCode()));
				statisticsVO.setRecommendFeedbackTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.推荐赠送.getCode()));
				statisticsVO.setPrizeRedemptionTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.奖品兑换.getCode()));
				statisticsVO.setPrizeRedemptionReturnTotal(walletHistoryService.sumWalletHistory(MoneyTypeEnum.兑换退还.getCode()));
				BigDecimal 发红包 = walletHistoryService.sumWalletHistory(MoneyTypeEnum.FHB.getCode());
				BigDecimal 收红包 = walletHistoryService.sumWalletHistory(MoneyTypeEnum.SHB.getCode());
				BigDecimal 红包退回 = walletHistoryService.sumWalletHistory(MoneyTypeEnum.HBTH.getCode());
				statisticsVO.setRedPacketNoDrawTotal(发红包.subtract(收红包).subtract(红包退回));
				BigDecimal 发转账 = walletHistoryService.sumWalletHistory(MoneyTypeEnum.FZZ.getCode());
				BigDecimal 收转账 = walletHistoryService.sumWalletHistory(MoneyTypeEnum.SZZ.getCode());
				BigDecimal 转账退回 = walletHistoryService.sumWalletHistory(MoneyTypeEnum.ZHTH.getCode());
				statisticsVO.setTransferNoDrawTotal(发转账.subtract(收转账).subtract(转账退回));
				statisticsVO.setRegisterUserTotal(userService.sumUserRegisterTotal(null));
				statisticsVO.setTodayRegisterUserTotal(userService.sumUserRegisterTotal(DateUtil.now()));
				statisticsVO.setBusinessTotal(businessService.getEnableBusinessList(null,null).size());
				statisticsVO.setOnlineUserTotal(bladeRedis.keys("appToken_*").size());
				return statisticsVO;
			}
		});

		// 近7日活跃
		Future<List<UserStatisticsVO>> loginFuture = asyncTaskExecutor.submit(new Callable<List<UserStatisticsVO>>() {
			@Override
			public List<UserStatisticsVO> call() {
				return userLoginCountService.selectUserLoginCountByDay(CountType.PER_DAY_LOGIN.getValue());
			}
		});
		// 7日新增用户
		Future<List<UserStatisticsVO>> registerFuture = asyncTaskExecutor.submit(new Callable<List<UserStatisticsVO>>() {
			@Override
			public List<UserStatisticsVO> call() {
				return userLoginCountService.selectUserLoginCountByDay(CountType.PER_DAY_REGISTER.getValue());
			}
		});
		// 7日新增商户
		Future<List<UserStatisticsVO>> businessFuture = asyncTaskExecutor.submit(new Callable<List<UserStatisticsVO>>() {
			@Override
			public List<UserStatisticsVO> call() throws Exception {
				return userLoginCountService.selectUserLoginCountByDay(CountType.PER_DAY_BUSINESS.getValue());
			}
		});
		// 实时在线用户统计
		Future<List<UserStatisticsVO>> realTimeOnlineFuture = asyncTaskExecutor.submit(new Callable<List<UserStatisticsVO>>() {
			@Override
			public List<UserStatisticsVO> call() throws Exception {
				return userLoginCountService.selectUserLoginCountByHour(CountType.ONLINE_USER.getValue());
			}
		});
		IndexStatisticsVO statisticsVO = future.get();
		List<UserStatisticsVO> loginCount = loginFuture.get();
		List<UserStatisticsVO> registerCount = registerFuture.get();
		List<UserStatisticsVO> businessCount = businessFuture.get();
		List<UserStatisticsVO> realTimeOnlineCount = realTimeOnlineFuture.get();
		statisticsVO.setLoginCount(loginCount);
		statisticsVO.setRegisterCount(registerCount);
		statisticsVO.setBusinessCount(businessCount);
		statisticsVO.setRealTimeOnlineCount(realTimeOnlineCount);
		return statisticsVO;
	}
}
