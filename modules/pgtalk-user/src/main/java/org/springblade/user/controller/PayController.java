package org.springblade.user.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserPay;
import org.springblade.im.user.enums.SmsType;
import org.springblade.user.model.dto.BioCodeDTO;
import org.springblade.user.service.SmsService;
import org.springblade.user.service.UserPayService;
import org.springblade.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "支付密码")
@Controller
@RequestMapping(value = "/pay", method = {RequestMethod.GET, RequestMethod.POST})

public class PayController {

	@Autowired
	private UserPayService userPayService;

	@Autowired
	private SmsService smsService;

	@Autowired
	private UserService userService;

	@Login
	@ApiOperation("设置支付密码")
	@RequestMapping("/setPayPwd")
	@ResponseBody
	@RedisLock(value = "SetPayPwdLock:", param = "#loginUserId")
	public Result setPayPwd(String pwd, @ApiIgnore @LoginUser Long loginUserId,
							@RequestParam(defaultValue = "") String validateNum) {
		ImUser user = PGTalkUserCache.getImUser(loginUserId);
		if(smsService.expiredValidate(user.getMobile(), SmsType.支付密码.getCode())){
			return Result.createFail(TipConstant.VALID_CODE_EXPIRED);
		} else if (!smsService.equalValidate(user.getMobile(), SmsType.支付密码.getCode(), validateNum)) {
			return Result.createFail(TipConstant.VALID_CODE_INCORRECT);
		}
		return userPayService.setPayPwd(loginUserId, pwd);
	}

	@Login
	@ApiOperation("设置生物识别密码")
	@PostMapping("/setBioCode")
	@ResponseBody
	public Result setBioCode(@ApiIgnore @LoginUser Long loginUserId, @RequestBody BioCodeDTO dto) {
		return userPayService.setBioCode(loginUserId, dto);
	}

	@Login
	@ApiOperation("校验支付密码")
	@RequestMapping("/validatePayPwd")
	@ResponseBody
	public Result validatePayPwd(String pwd, @ApiIgnore @LoginUser Long loginUserId) {
		return userPayService.validatePayPwd(loginUserId, pwd);
	}

	@Login
	@ApiOperation("获取支付信息")
	@RequestMapping("/getPayInfo")
	@ResponseBody
	public Result<Map<String,Object>> getPayInfo(@ApiIgnore @LoginUser Long loginUserId) {
		Map<String,Object> data = new HashMap<>();
		UserPay payInfo = userPayService.findByUserId(loginUserId);
		data.put("payInfo", (payInfo != null && StringUtils.isNotBlank(payInfo.getSalt())) ? "true" : "");
		return Result.data(data);
	}
}
