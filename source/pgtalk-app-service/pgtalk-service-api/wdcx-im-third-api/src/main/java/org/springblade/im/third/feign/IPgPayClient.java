package org.springblade.im.third.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 巴士
 *
 * @author Tyd
 * @date 2021-02-19 14:17
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IPgPayClient {

	String API_PREFIX = "/client";
	String CANCEL = API_PREFIX + "/pg-order-cancel";

	/**
	 * 取消过期订单
	 * @return
	 */
	@GetMapping(CANCEL)
	R cancelExpiredPaymentOrder();
}
