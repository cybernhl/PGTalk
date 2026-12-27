package org.springblade.im.activity.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springblade.im.activity.vo.ReligiousPayOrderVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ACTIVITY_NAME
)
public interface IReligiousBlessingClient {

	String API_PREFIX = "/client";
	String GET_RELIGIOUS_BLESSING_ORDER = API_PREFIX + "/get-religious-blessing-order";
	String UPDATE_RELIGIOUS_BLESSING_ORDER_STATUS = API_PREFIX + "/update-religious-blessing-order-status";
	String RELIGIOUS_BLESSING_PAY_SUCCESS = API_PREFIX + "/religious-blessing-pay-success";
	String GET_RELIGIOUS_BLESSING_CONFIG = API_PREFIX + "/get-religious-blessing-config";

	@GetMapping(GET_RELIGIOUS_BLESSING_CONFIG)
	R<ReligiousBlessingConfig> getReligiousBlessingConfig(@RequestParam Long templeId);

	@GetMapping(GET_RELIGIOUS_BLESSING_ORDER)
	R<ReligiousBlessingOrder> getReligiousBlessingOrder(@RequestParam Long userId, @RequestParam String orderNo);

	@PostMapping(UPDATE_RELIGIOUS_BLESSING_ORDER_STATUS)
	void updateReligiousBlessingOrderStatus(@RequestParam String orderNo, @RequestParam Integer code);

	@PostMapping(RELIGIOUS_BLESSING_PAY_SUCCESS)
	R<ReligiousPayOrderVO> religiousBlessingPaySuccess(@RequestBody ReligiousBlessingOrder blessingOrder);
}
