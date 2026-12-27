package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 電子發票信息
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IElectronInvoiceClient {

	String API_PREFIX = "/client";
	String CREATEYESTERDAYINVOICE = API_PREFIX + "/create-yesterday-invoice";

	/**
	 *創建用戶昨天的消費記錄
	 *
	 */
	@GetMapping(CREATEYESTERDAYINVOICE)
	R createYesterdayInvoice(String date) throws Exception;
}
