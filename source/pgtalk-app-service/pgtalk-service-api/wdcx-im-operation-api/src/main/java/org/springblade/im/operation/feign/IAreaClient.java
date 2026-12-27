package org.springblade.im.operation.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.operation.entity.AreaInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_OPERATION_NAME
)
public interface IAreaClient {
	String API_PREFIX = "/client";
	String GET_AREA_INFO_LIST = API_PREFIX + "/get-area-info-list";


	@PostMapping(GET_AREA_INFO_LIST)
	R<List<AreaInfo>> getAreaInfoList();
}
