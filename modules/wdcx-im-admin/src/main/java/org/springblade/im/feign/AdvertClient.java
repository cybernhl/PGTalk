package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.feign.IAdverClient;
import org.springblade.im.service.IAdvertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

@ApiIgnore()
@RestController
@AllArgsConstructor
public class AdvertClient implements IAdverClient {

	private IAdvertService advertService;

	/**
	 * 下架過期廣告
	 */
	@Override
	public R handlingExpiredAdvert() {
		advertService.handlingExpiredAdvert();
		return R.status(true);
	}
}
