package org.springblade.operation.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.utils.Result;
import org.springblade.im.operation.entity.Advert;
import org.springblade.operation.service.AdvertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


/**
 * 广告
 *
 * @author Tyd
 * @date 2020/4/10 10:46
 */
@Api(tags = "广告")
@Controller
@RequestMapping("/advert")
public class AdvertController {

	@Autowired
	private AdvertService advertService;

	@Login
	@ApiOperation("广告列表")
	@GetMapping("/advertList")
	@ResponseBody
	public Result advertList(@RequestParam(value = "type", defaultValue = "0") Integer advertType, @RequestParam(defaultValue = "0") Integer appType) {
		return advertService.advertList(advertType, appType);
	}

	@ApiOperation("广告页面")
	@GetMapping("/index")
	public String index() {
		return "advert";
	}

	@ApiOperation("广告详情")
	@RequestMapping(value = "/detail",method = {RequestMethod.GET,RequestMethod.POST})
	@ResponseBody
	public Result<Advert> detail(@RequestParam(value = "advertId") Long anId) {
		return advertService.detail(anId);
	}

}
