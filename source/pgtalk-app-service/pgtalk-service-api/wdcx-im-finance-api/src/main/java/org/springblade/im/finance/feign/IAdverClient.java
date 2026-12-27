package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 廣告
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IAdverClient {

	String API_PREFIX = "/client";
	String HAND_LING_EXPIRED_ADVERT = API_PREFIX + "/hand-ling-expired-advert";

	/**
	 * 下架過期廣告
	 */
	@GetMapping(HAND_LING_EXPIRED_ADVERT)
	R handlingExpiredAdvert();
}
