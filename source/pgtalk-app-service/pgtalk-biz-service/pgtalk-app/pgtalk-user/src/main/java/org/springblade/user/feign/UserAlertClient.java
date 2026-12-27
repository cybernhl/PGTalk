package org.springblade.user.feign;

import org.springblade.core.tool.api.R;
import org.springblade.im.user.feign.IUserAlertClient;
import org.springblade.user.service.UserAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author Tyd
 * @date 2021/04/28 16:31
 */
@ApiIgnore()
@RestController
public class UserAlertClient implements IUserAlertClient {

	@Autowired
	private UserAlertService userAlertService;

	@Override
	public R sendAlert() {
		boolean success = userAlertService.sendAlert();
		return R.status(success);
	}
}
