package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.user.service.UserBankCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 用户银行卡
 *
 * @author Tyd
 * @date 2021/06/10 10:21
 */
@Api(tags = "用户银行卡")
@Controller
@RequestMapping(value = "/bankCard")

public class UserBankController {

	@Autowired
	private UserBankCardService userBankCardService;

	@Login
	@ApiOperation("银行卡列表")
	@PostMapping("/bankList")
	@ResponseBody
	public Result<List<UserBankCard>> bankList(@ApiIgnore @LoginUser Long loginUserId) {
		return userBankCardService.getCardList(loginUserId);
	}

	@ApiOperation("银行卡列表")
	@Login
	@GetMapping("/getBankCardList")
	@ResponseBody
	public Result<List<UserBankCard>> getBankCardList(@ApiIgnore @LoginUser Long loginUserId) {
		return userBankCardService.getBankCardList(loginUserId);
	}

	@ApiOperation("绑定银行卡")
	@Login
	@PostMapping("/bindingCard")
	@ResponseBody
	public Result bindingCard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserBankCard userBankCard) {
		userBankCard.setUserId(loginUserId);
		return userBankCardService.bandingCard(userBankCard);
	}

	@ApiOperation(value = "删除银行卡")
	@Login
	@PostMapping("/removeBank")
	@ResponseBody
	public Result removeBank(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserBankCard userBankCard) {
		return userBankCardService.removeBank(loginUserId, userBankCard.getId());
	}

	@ApiOperation(value = "设置默认银行卡")
	@Login
	@PostMapping("/setDefaultBankCard")
	@ResponseBody
	public Result setDefaultBankCard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserBankCard userBankCard) {
		return userBankCardService.setDefaultBankCard(loginUserId, userBankCard.getId());
	}
}
