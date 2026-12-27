package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.im.third.entity.Application;
import org.springblade.third.model.dto.ImAuthDTO;
import org.springblade.third.service.ApplicationService;
import org.springblade.third.service.ThirdAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * 应用程序
 *
 * @author Tyd
 * @date 2020/12/25 17:43
 */
@Api(tags = "应用程序")
@Controller
@RequestMapping("/application")
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

	@Autowired
	private ThirdAuthService thirdAuthService;

    @Login
    @ApiOperation("应用程序入口")
    @PostMapping("/main")
    @ResponseBody
    public Result<Map<String,Object>> main() {
        return applicationService.main();
    }

    @Login
    @ApiOperation("应用程序列表")
    @PostMapping("/list")
    @ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "业务类型 0 欢乐天地 1 合作商家", paramType = "query", dataType = "integer"),
	})
    public Result<List<Application>> list(@RequestParam(defaultValue = "0") Integer type) {
        return applicationService.getApplicationList(type);
    }

	@ApiOperation("第三方应用程序")
	@PostMapping("/getThirdApplication")
	@ResponseBody
	@ApiImplicitParams({
		@ApiImplicitParam(name = "type", value = "业务类型 0 欢乐天地 1 合作商家", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "appType", value = "應用類型 dw 多多錢包 cq CQ理髮", paramType = "query", dataType = "string"),
	})
	public Result<Application> getThirdApplication(@RequestParam(defaultValue = "1") Integer type, @RequestParam String appType) {
		return Result.data(applicationService.getThirdApplication(type, appType));
	}

	@Login
	@ApiOperation("獲取授權碼")
	@PostMapping("/authCode")
	@ResponseBody
	public Result authCode(@RequestBody ImAuthDTO imAuthDTO, @ApiIgnore @LoginUser Long loginUserId) {
		imAuthDTO.setUserId(loginUserId);
		return thirdAuthService.authCode(imAuthDTO);
	}
}
