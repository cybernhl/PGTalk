package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.feign.IElectronInvoiceClient;
import org.springblade.im.service.IElectronInvoiceService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 電子發票信息
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class ElectronInvoiceClient implements IElectronInvoiceClient {

	private IElectronInvoiceService electronInvoiceService;

	@Override
	public R createYesterdayInvoice(String date) throws Exception{
		return electronInvoiceService.createYesterdayInvoice(date);
	}
}
