package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.third.common.sign.annotation.ThirdSign;
import org.springblade.third.model.dto.CommonRequestDTO;
import org.springblade.third.model.dto.LoginAuthDTO;
import org.springblade.third.service.ThirdAuthService;
import org.springblade.third.service.ThirdRechargeService;
import org.springblade.third.service.impl.ThirdAccessMethodConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Api(tags = "第三方")
@Controller
@RequestMapping(value = "/api",method = {RequestMethod.GET,RequestMethod.POST})
@CrossOrigin(origins ="*")
public class ThirdApiController {

	@Autowired
	private ThirdAccessMethodConfiguration thirdAccessMethodConfiguration;

	@Autowired
	private ThirdRechargeService thirdRechargeService;

	@Autowired
	private ThirdAuthService thirdAuthService;

	@ApiOperation("金砖授权登录")
	@RequestMapping("/jz/jzAuthLogin")
	@ResponseBody
	public Result jzAuthLogin() {
		return thirdAccessMethodConfiguration.getThirdAccessService("jz").authorization();
	}

	@ApiOperation("获取金砖用户信息")
	@RequestMapping("/jz/getUserInfo")
	@ResponseBody
	public Result getUserInfo(String data) {
		return thirdAccessMethodConfiguration.getThirdAccessService("jz").getUserInfo(data);
	}

	@ApiOperation("金砖充值")
	@ThirdSign
	@RequestMapping("/jz/recharge")
	@ResponseBody
	public ApiResult recharge(@RequestBody CommonRequestDTO commonRequestDTO) {
		String data = commonRequestDTO.getInput_Data();
		return thirdRechargeService.recharge(data);
	}

	@ApiOperation("授權")
	@PostMapping("/authorize")
	@ResponseBody
	public Result authorize(@RequestBody LoginAuthDTO loginAuthDTO) {
		return thirdAuthService.authorize(loginAuthDTO);
	}
}
