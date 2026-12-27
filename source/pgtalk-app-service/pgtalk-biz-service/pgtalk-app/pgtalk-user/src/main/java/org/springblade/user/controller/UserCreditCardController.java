package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.dto.UpdateCreditCardDTO;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.vo.CreditCardVO;
import org.springblade.user.service.IUserCreditCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/09/11 11:26
 */
@Api(tags = "用户信用卡")
@Controller
@RequestMapping(value = "/userCreditCard")
public class UserCreditCardController {

	@Autowired
	private IUserCreditCardService userCreditCardService;

	@ApiOperation("信用卡列表")
	@GetMapping("/creditCardList")
	@ResponseBody
	public Result<List<CreditCardVO>> getCreditCardList(@ApiIgnore @LoginUser Long loginUserId) {
		return userCreditCardService.getCreditCardList(loginUserId);
	}

	@ApiOperation("信用卡详情")
	@GetMapping("/creditCard/{id}")
	@ResponseBody
	public Result<UserCreditCard> getCreditCardDetail(@ApiIgnore @LoginUser Long loginUserId, @PathVariable Long id) {
		return userCreditCardService.getCreditCardDetail(loginUserId, id);
	}

	@ApiOperation("绑定信用卡")
	@PostMapping("/bandingUserCreditCard")
	@ResponseBody
	public Result<UserCreditCard> bandingUserCreditCard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UserCreditCardDTO userCreditCardDTO) {
		return userCreditCardService.bandingUserCreditCard(loginUserId, userCreditCardDTO);
	}

	@ApiOperation("更新信用卡")
	@PostMapping("/updateUserCreditCard")
	@ResponseBody
	public Result<UserCreditCard> updateUserCreditCard(@ApiIgnore @LoginUser Long loginUserId, @RequestBody UpdateCreditCardDTO updateCreditCardDTO) {
		return userCreditCardService.updateUserCreditCard(loginUserId, updateCreditCardDTO);
	}

	@ApiOperation("设置默认信用卡")
	@GetMapping("/setDefaultBankCard/{creditCardId}")
	@ResponseBody
	public Result<UserCreditCard> updateUserCreditCard(@ApiIgnore @LoginUser Long loginUserId, @PathVariable String creditCardId) {
		return userCreditCardService.setDefaultBankCard(loginUserId, Func.toLong(creditCardId, 0L));
	}

	@ApiOperation("删除信用卡")
	@GetMapping("/removeCreditCard/{creditCardId}")
	@ResponseBody
	public Result<UserCreditCard> removeUserCreditCard(@ApiIgnore @LoginUser Long loginUserId, @PathVariable String creditCardId, @RequestParam String payPwd) {
		return userCreditCardService.removeUserCreditCard(loginUserId, Func.toLong(creditCardId, 0L), payPwd);
	}
}
