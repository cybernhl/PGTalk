package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 匯款
 *
 * @author Tyd
 * @date 2020/07/31 14:33
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface ILineRechargeClient {

	String API_PREFIX = "/client";
	String CANCEL_REMITTANCE_ORDER = API_PREFIX + "/cancel-remittance-order";
	String CANCEL_EXPIRED_REMITTANCE_ORDER = API_PREFIX + "/cancel-expired-remittance-order";

	/**
	 * 取消過期匯款訂單
	 *
	 * @return
	 */
	@PostMapping(CANCEL_REMITTANCE_ORDER)
	R cancelRemittanceOrder();

	@PostMapping(CANCEL_EXPIRED_REMITTANCE_ORDER)
    R cancelExpiredRemittanceOrder(@RequestParam String remittanceType, @RequestParam Integer minute);

}
