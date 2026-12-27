package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.service.IUserPayOrdersService;
import org.springblade.im.third.feign.IPgPayClient;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * PG支付
 * @author Tyd
 * @date 2021/03/30 19:23
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class PgPayClient implements IPgPayClient {

	private final IUserPayOrdersService userPayOrdersService;

	@Override
	public R cancelExpiredPaymentOrder() {
		return userPayOrdersService.cancelExpiredPaymentOrder();
	}
}
