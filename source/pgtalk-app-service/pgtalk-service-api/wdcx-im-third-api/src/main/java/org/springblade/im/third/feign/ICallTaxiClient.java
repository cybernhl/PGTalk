package org.springblade.im.third.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_THIRD_NAME
)
public interface ICallTaxiClient {

	String API_PREFIX = "/client";
	String UPDATE_DISPATCH_QUERY = API_PREFIX + "/update-dispatch-query";

	@PostMapping(UPDATE_DISPATCH_QUERY)
	R updateDispatchQuery(@RequestParam Long userId);
}
