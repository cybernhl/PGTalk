package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.third.service.ThirdRechargeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

@Api(tags = "钱包")
@Controller
@RequestMapping(value = "/wallet", method = {RequestMethod.GET, RequestMethod.POST})

public class WalletController {

	@Autowired
	private ThirdRechargeService thirdRechargeService;

	@ApiOperation("初始化")
	@Login
	@RequestMapping("/getMain")
	@ResponseBody
	public Result getMain(@ApiIgnore @LoginUser Long loginUserId, @RequestParam(defaultValue = "jz") String type) {
		return thirdRechargeService.getMain(loginUserId, type);
	}

	@Login
	@ApiOperation("充值")
	@PostMapping("/recharge")
	@ResponseBody
	public Result recharge(@RequestBody OrderDTO orderDTO, @ApiIgnore @LoginUser Long loginUserId) {
		orderDTO.setUserId(loginUserId);
		return thirdRechargeService.recharge(orderDTO);
	}
}
