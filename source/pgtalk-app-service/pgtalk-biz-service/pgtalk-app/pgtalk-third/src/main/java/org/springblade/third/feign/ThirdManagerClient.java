package org.springblade.third.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.im.third.entity.MerchantManager;
import org.springblade.im.third.feign.IThirdManagerClient;
import org.springblade.third.service.ApplicationManagerService;
import org.springblade.third.service.MerchantManagerService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author Tyd
 * @date 2021/08/31 17:01
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class ThirdManagerClient implements IThirdManagerClient {

	private MerchantManagerService merchantManagerService;

	private ApplicationManagerService applicationManagerService;

	@Override
	public R<MerchantManager> getMerchantManager(String appId) {
		MerchantManager merchantManager = merchantManagerService.getMerchantInfoByMchId(appId);
		if (Func.isEmpty(merchantManager)) {
			return R.fail("商戶號不存在");
		}
		return R.data(merchantManager);
	}

	@Override
	public R<ApplicationManager> getApplicationManager(String appId) {
		ApplicationManager applicationManager = applicationManagerService.getApplicationByAppId(appId);
		if (Func.isEmpty(applicationManager)) {
			return R.fail("應用不存在");
		}
		return R.data(applicationManager);
	}
}
