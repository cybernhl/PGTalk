package org.springblade.user.controller;

import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.user.service.impl.OssAuthTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value = "/upload")

public class UploadController {

	@Autowired
	private OssAuthTokenService ossAuthTokenService;

	@Login
	@ApiOperation("獲取上傳阿里雲憑證")
	@PostMapping("/aLiYunToken")
	@ResponseBody
	public Result aLiYunToken() {
		return ossAuthTokenService.getOssStsToken();
	}

	@Login
	@ApiOperation("獲取谷歌上傳配置")
	@GetMapping("/googleStorageConfig")
	@ResponseBody
	public Result googleStorageConfig() {
		return ossAuthTokenService.getGoogleCloudStorageConfig();
	}
}
