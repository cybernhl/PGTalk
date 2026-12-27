package org.springblade.third.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.third.service.IDeliveryConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Api(tags = "通用")
@Slf4j
@Controller

@RequestMapping("/common")
public class CommonController {

	@Autowired
	private IDeliveryConfigService deliveryConfigService;

	@ApiOperation("獲取外送市場")
	@ResponseBody
	@GetMapping("/marketType")
	public Result<Map<String,String>> getArea() {
		return Result.data(deliveryConfigService.getMarketType());
	}
}
