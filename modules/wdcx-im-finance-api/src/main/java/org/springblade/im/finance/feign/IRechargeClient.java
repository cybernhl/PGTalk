package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface IRechargeClient {

	String API_PREFIX = "/client";
	String SUM_RECHARGE_PG_TOTAL = API_PREFIX + "/sum-recharge-pg-total";

	@PostMapping(SUM_RECHARGE_PG_TOTAL)
    R<BigDecimal> sumRechargePgTotal(@RequestParam Long userId, @RequestParam Long startTime, @RequestParam Long endTime);
}
