package org.springblade.im.operation.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.IndexPublicModule;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_OPERATION_NAME
)
public interface IndexConfigClient {

	String API_PREFIX = "/client";
	String GET_INDEX_PUBLIC_MODULE = API_PREFIX + "/get-index-public-module";

	@PostMapping(GET_INDEX_PUBLIC_MODULE)
	R<IndexPublicModule> getIndexPublicModule(@RequestParam Integer modelType);
}
