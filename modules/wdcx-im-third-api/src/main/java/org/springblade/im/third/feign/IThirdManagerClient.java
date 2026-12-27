package org.springblade.im.third.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.im.third.entity.MerchantManager;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 第三方账号管理
 *
 * @author Tyd
 * @date 2021-02-19 14:17
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_THIRD_NAME
)
public interface IThirdManagerClient {

	String API_PREFIX = "/client";
	String GET_MERCHANT_MANAGER = API_PREFIX + "/get-merchant-manager";
	String GET_APPLICATION_MANAGER = API_PREFIX + "/get-application-manager";

	@GetMapping(GET_MERCHANT_MANAGER)
	R<MerchantManager> getMerchantManager(@RequestParam String appId);

	@GetMapping(GET_APPLICATION_MANAGER)
	R<ApplicationManager> getApplicationManager(@RequestParam String appId);
}
