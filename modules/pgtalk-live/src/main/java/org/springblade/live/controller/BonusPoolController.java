package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.live.model.vo.BonusPoolInvestAmountInfoVO;
import org.springblade.live.model.vo.BonusPoolInvestWinRecordVO;
import org.springblade.live.model.vo.BonusPoolLotteryVO;
import org.springblade.live.model.vo.BonusPoolVO;
import org.springblade.live.service.ILiveBonusPoolInvestAmountService;
import org.springblade.live.service.ILiveBonusPoolInvestRecordService;
import org.springblade.live.service.ILiveBonusPoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.util.List;

/**
 * 獎金池
 *
 * @author Tyd
 * @date 2022-11-08 14:47
 */
@Api(tags = "獎金池")
@RestController
@RequestMapping("/bonusPool")
public class BonusPoolController {

	@Autowired
	private ILiveBonusPoolService liveBonusPoolService;

	@Autowired
	private ILiveBonusPoolInvestAmountService liveBonusPoolInvestAmountService;

	@Autowired
	private ILiveBonusPoolInvestRecordService liveBonusPoolInvestRecordService;

	@ApiOperation("投入金額列表")
	@GetMapping("/list")
	public Result<List<BonusPoolInvestAmountInfoVO>> getLiveBonusPoolInvestAmountList() {
		return Result.data(liveBonusPoolInvestAmountService.getLiveBonusPoolInvestAmountList());
	}

	@ApiOperation("投入獎金池")
	@GetMapping("/invest")
	public Result<BonusPoolLotteryVO> invest(@ApiIgnore @LoginUser Long loginUserId, @RequestParam BigDecimal amount) {
		return liveBonusPoolService.invest(loginUserId, amount);
	}

	@ApiOperation("獎金池金額")
	@GetMapping("/bonusPoolMoney")
	public Result<BonusPoolVO> bonusPoolMoney() {
		return Result.data(liveBonusPoolService.bonusPoolMoney());
	}

	@ApiOperation("獎金池上榜名單")
	@GetMapping("/winRecord")
	public Result<List<BonusPoolInvestWinRecordVO>> winRecord() {
		return Result.data(liveBonusPoolInvestRecordService.getLiveBonusPoolWinRecord());
	}
}
