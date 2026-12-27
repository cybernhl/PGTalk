package org.springblade.finance.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.finance.service.WalletHistoryService;
import org.springblade.finance.service.WalletService;
import org.springblade.finance.service.WithdrawService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;

@Api(tags = "钱包")
@Controller
@RequestMapping(value = "/wallet", method = {RequestMethod.GET, RequestMethod.POST})

public class WalletController {

	@Autowired
	private WalletService walletService;

	@Autowired
	private WithdrawService withdrawService;

	@Autowired
	private WalletHistoryService walletHistoryService;

	/**
	 * 获取余额
	 *
	 * @return
	 */
	@ApiOperation("获取余额")
	@Login
	@RequestMapping("/getBalance")
	@ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "walletType", value = "钱包类型 0 普通账户 1 直播账户 2 商家账户 3 声聊账户 4 钻石账户 5 直播钻石账户 6. PT账户")
	})
	public Result getBalance(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "0") Integer walletType) {
		if (loginUserId > 0) {
			BigDecimal balance = walletService.getBalance(loginUserId, WalletAccountEnum.getEnumByCode(walletType));
			return Result.createSuccessData(balance);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 资金详情
	 *
	 * @param loginUserId
	 * @return
	 */
	@Login
	@ApiOperation("资金详情")
	@RequestMapping("/walletDetail")
	@ResponseBody
	public Result walletDetail(@ApiIgnore @LoginUser Long loginUserId) {
		if (loginUserId > 0) {
			return walletService.walletDetail(loginUserId);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 获取账单
	 *
	 * @param loginUserId
	 * @return
	 */
	@Login
	@ApiOperation("获取账单")
	@RequestMapping("/getWalletHistory")
	@ResponseBody
	public Result getWalletHistory(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") int pageNo, @RequestParam(defaultValue = "0") int walletType, @RequestParam(required = false) String version) {
		if (loginUserId > 0) {
			return walletHistoryService.getWalletHistory(loginUserId, pageNo, walletType, version);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@ApiOperation("获取直播账单账单")
	@RequestMapping("/getLiveWalletHistory")
	@ResponseBody
	public Result getLiveWalletHistory(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "1") int pageNo) {
		if (loginUserId > 0) {
			return walletHistoryService.getLiveWalletHistory(loginUserId, pageNo);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Login
	@ApiOperation("提现")
	@PostMapping("/withdraw")
	@ResponseBody
	public Result withdraw(@RequestBody OrderDTO orderDTO, @ApiIgnore @LoginUser Long loginUserId) {
		orderDTO.setUserId(loginUserId);
		return withdrawService.withdraw(orderDTO);
	}

	@Login
	@ApiOperation("提现记录")
	@GetMapping("/withdrawRecord")
	@ResponseBody
	public Result withdrawRecord(@ApiIgnore @LoginUser Long loginUserId,
								 @RequestParam(defaultValue = "1") int pageNo,
								 @RequestParam(defaultValue = "0") int payType) {
		return withdrawService.getWithdrawList(loginUserId, payType, pageNo);
	}

}
