package org.springblade.user.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.entity.UserAuths;
import org.springblade.im.user.feign.IUserThirdAuthClient;
import org.springblade.user.service.UserAuthsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 用户第三方授权
 *
 * @author Tyd
 * @date 2021/06/09 17:46
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class UserThirdAuthClient implements IUserThirdAuthClient {

	@Autowired
	private UserAuthsService userAuthsService;

	@Override
	public R<UserAuths> getUserThirdAuth(long userId, String type) {
		UserAuths auths = userAuthsService.findUserAuthsByUserIdAndType(userId, type);
		if (Func.isEmpty(auths)) {
			return R.fail("尚未授权绑定");
		}
		return R.data(auths);
	}

	@Override
	public R<UserAuths> getUserThirdAuthByUid(String type, String uid) {
		UserAuths auths = userAuthsService.findUserAuthsByTypeAndIdentifier(type, uid);
		if (Func.isEmpty(auths)) {
			return R.fail("尚未授权绑定");
		}
		return R.data(auths);
	}

	@Override
	public R<Boolean> bindUserAuth(Long userId, String type, String uid, String account, String extendData) {
		return R.status(userAuthsService.bindUserAuth(userId, type, uid, account, extendData));
	}

	@Override
	public R<Boolean> unBindUserAuth(Long userId, String type) {
		return R.status(userAuthsService.removeAuthsInfo(userId, type));
	}
}
