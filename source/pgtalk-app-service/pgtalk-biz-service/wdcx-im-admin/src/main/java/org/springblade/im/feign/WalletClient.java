package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.Wallet;
import org.springblade.im.finance.feign.IWalletClient;
import org.springblade.im.service.IWalletService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * Wallet Feign
 *
 * @author Chill
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class WalletClient implements IWalletClient {

	private IWalletService walletService;

	@Override
	public R<List<Wallet>> walletList() {
		return R.data(walletService.statisticsHoldingCurrencyUser());
	}

}
