package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.Withdraw;
import org.springblade.im.finance.feign.IWithdrawClient;
import org.springblade.im.service.IWithdrawService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * Notice Feign
 *
 * @author Chill
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class WithdrawClient implements IWithdrawClient {

	private IWithdrawService withdrawService;

	@Override
	public R<List<Withdraw>> withdrawList(Integer status) {
		return R.data(withdrawService.getWithdrawList(status));
	}

	@Override
	@RedisLock("BatchSquareAccounts")
	public R withdraw(Integer checkoutPeriod) {
		return withdrawService.batchSquareAccounts(checkoutPeriod);
	}
}
