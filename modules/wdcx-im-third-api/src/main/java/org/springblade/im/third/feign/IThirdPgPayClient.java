package org.springblade.im.third.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.third.entity.UserPayOrders;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Map;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_THIRD_NAME
)
public interface IThirdPgPayClient {

	String API_PREFIX = "/client";
	String GET_PAY_ORDER_BY_ID = API_PREFIX + "/get-pay-order-by-id";
	String GET_PAY_ORDER = API_PREFIX + "/get-pay-order";
	String UPDATE_PAY_ORDER_STATUS = API_PREFIX + "/update-pay-order-status";
	String PG_PAY_SUCCESS = API_PREFIX + "/pg-pay-success";
	String SUM_THIRD_RECHARGE_PG_TOTAL = API_PREFIX + "/sum-third-recharge-pg-total";

	@PostMapping(GET_PAY_ORDER_BY_ID)
	R<UserPayOrders> getPayOrderById(@RequestParam String orderNo);

	@PostMapping(GET_PAY_ORDER)
	R<UserPayOrders> getPayOrder(@RequestParam String mchId, @RequestParam String orderNo);

	@PostMapping(UPDATE_PAY_ORDER_STATUS)
	void updatePayOrderStatus(@RequestParam String orderNo, @RequestParam Integer code, @RequestParam String msg);

	@PostMapping(PG_PAY_SUCCESS)
	R<Map<String, Object>> pgPaySuccess(@RequestBody UserPayOrders userPayOrders);

	@PostMapping(SUM_THIRD_RECHARGE_PG_TOTAL)
	R<BigDecimal> sumThirdRechargePgTotal(@RequestParam Long userId, @RequestParam String orderNo, @RequestParam Long startTime, @RequestParam Long endTime);
}
