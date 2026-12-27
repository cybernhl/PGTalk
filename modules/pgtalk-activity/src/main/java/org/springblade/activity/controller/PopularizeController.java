package org.springblade.activity.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.activity.model.vo.PopularizeInfoVO;
import org.springblade.activity.service.IPopularizeActivityService;
import org.springblade.activity.service.IPopularizeSettlementRecordService;
import org.springblade.activity.service.PopularizeRecordsService;
import org.springblade.activity.service.PopularizeUserService;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.PopularizeSettlementRecord;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * @author Tyd
 * @date 2021/06/02 16:42
 */
@Api(tags = "铁粉计划")
@RestController
@RequestMapping(value = "/popularize")

public class PopularizeController {

	@Autowired
	private PopularizeUserService popularizeUserService;

	@Autowired
	private IPopularizeSettlementRecordService popularizeSettlementRecordService;

	@Autowired
	private IPopularizeActivityService popularizeActivityService;

	@Autowired
	private PopularizeRecordsService popularizeRecordsService;

	@Autowired
	private IFinanceClient financeClient;

	@Login
	@ApiOperation("结算记录")
	@PostMapping("/getPopularizeSettlementRecordList")
	@ResponseBody
	public Result<PgPage<PopularizeSettlementRecord>> getPopularizeSettlementRecordList(@ApiIgnore @LoginUser Long loginUserId, @RequestBody PageDTO pageDTO) {
		return popularizeSettlementRecordService.getPopularizeSettlementRecordList(loginUserId, pageDTO);
	}

	/**
	 * 加入铁粉计划
	 */
	@Login
	@GetMapping("/joinPopularize")
	@ApiOperation("加入鐵粉計劃")
	public Result joinPopularize(@ApiIgnore @LoginUser Long loginUserId) {
		return popularizeUserService.createPopularizeUser(loginUserId);
	}

	@Login
	@GetMapping("/getPopularizeInfo")
	@ApiOperation(("獲取鐵粉計劃"))
	public Result getPopularizeInfo(@ApiIgnore @LoginUser Long loginUserId) {
		PopularizeInfoVO popularizeInfoVO = new PopularizeInfoVO();
		PopularizeActivity popularizeActivity = popularizeActivityService.getPopularizeActivity(IsEnable.enabled.getCode());
		BigDecimal rewardAmount = popularizeActivity.getReward();
		PopularizeUser popularizeUser = popularizeUserService.getPopularizeUser(loginUserId);
		if (popularizeUser != null) {
			// 1. 直接推薦人數
			Integer popularizeCount = popularizeUser.getPopularizeCount();
			// 2. 預期可領獎金
			BigDecimal maxReward = rewardAmount.multiply(new BigDecimal(String.valueOf(popularizeCount)));
			// 3. 推薦消費總額
			BigDecimal consumeMoney = getConsumeMoney(loginUserId);
			// 4. 可獲得獎金數
			BigDecimal toBeSettledMoney = getToBeSettledMoney(popularizeActivity.getFullCondition(),consumeMoney,maxReward);
			// 5. 累計獲得獎金數
			BigDecimal settledMoney = popularizeUser.getPopularizeMoney();
			// 7. 本月推薦人數
			int monthPopularizeCount = popularizeRecordsService.getMonthRecordsCount(popularizeUser.getUserId());
			popularizeInfoVO.setState(IsEnable.enabled.getCode());
			popularizeInfoVO.setPopularizeCount(popularizeCount);
			popularizeInfoVO.setMaxReward(maxReward);
			popularizeInfoVO.setConsumeMoney(consumeMoney);
			popularizeInfoVO.setToBeSettledMoney(toBeSettledMoney);
			popularizeInfoVO.setSettledMoney(settledMoney);
			popularizeInfoVO.setMonthPopularizeCount(monthPopularizeCount);
		}
		// 初始獎金
		BigDecimal initialMoney = new BigDecimal("100000");
		// 6. 平台累計送出獎金
		BigDecimal totalPopularizeSettleMoney = MoneyFormatUtils.add(popularizeUserService.getTotalPopularizeMoney(), initialMoney, 0, BigDecimal.ROUND_HALF_UP);
		popularizeInfoVO.setTotalPopularizeSettleMoney(totalPopularizeSettleMoney);
		popularizeInfoVO.setIntroduction(popularizeActivity.getIntroduction());
		popularizeInfoVO.setBanner(popularizeActivity.getBanner());
		return Result.data(popularizeInfoVO);
	}

	// 推薦消費總額
	private BigDecimal getConsumeMoney(Long userId) {
		List<Long> popularizeUserList = popularizeRecordsService.getPopularizeUserList(userId);
		Long startTime = getStartTime();
		BigDecimal consumptionMoney = BigDecimal.ZERO;
		if (popularizeUserList.size() > 0) {
			consumptionMoney = financeClient.sumConsumptionMoney(popularizeUserList, startTime, System.currentTimeMillis()).getData();
		}
		consumptionMoney = consumptionMoney == null ? BigDecimal.ZERO : consumptionMoney;
		return consumptionMoney;
	}

	private Long getStartTime (){
		return DateUtils.getStartTime(LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
	}

	private BigDecimal getToBeSettledMoney(Integer fullCondition, BigDecimal totalConsumeMoney, BigDecimal maxReward) {
		BigDecimal conditionRewardMoney = maxReward.multiply(MoneyFormatUtils.div(new BigDecimal(String.valueOf(fullCondition)), new BigDecimal("100"), MoneyFormatUtils.CURRENCY_PRECISION));
		BigDecimal toBeSettledMoney = maxReward;
		if (totalConsumeMoney.compareTo(conditionRewardMoney) < 0) {
			toBeSettledMoney = MoneyFormatUtils.div(MoneyFormatUtils.mul(totalConsumeMoney, maxReward, MoneyFormatUtils.CURRENCY_PRECISION), conditionRewardMoney, 0);
		}
		return toBeSettledMoney;
	}


}
