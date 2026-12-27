package org.springblade.im.user.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.user.entity.UserAuths;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_USER_NAME
)
public interface IUserThirdAuthClient {

	String API_PREFIX = "/client";
	String GET_USER_THIRD_AUTH = API_PREFIX + "/get-user-third-auth";
	String GET_USER_THIRD_AUTH_BY_UID = API_PREFIX + "/get-user-third-auth-by-uid";
	String BIND_USER_AUTH = API_PREFIX + "/bind-user-auth";
	String UN_BIND_USER_AUTH = API_PREFIX + "/un-bind-user-auth";

	@PostMapping(GET_USER_THIRD_AUTH)
	R<UserAuths> getUserThirdAuth(@RequestParam long userId, @RequestParam String type);

	@PostMapping(GET_USER_THIRD_AUTH_BY_UID)
	R<UserAuths> getUserThirdAuthByUid(@RequestParam String type, @RequestParam String uid);

	@PostMapping(BIND_USER_AUTH)
	R<Boolean> bindUserAuth(@RequestParam Long userId, @RequestParam String type, @RequestParam String uid, @RequestParam String account, @RequestParam String extendData);

	@PostMapping(UN_BIND_USER_AUTH)
	R<Boolean> unBindUserAuth(@RequestParam Long userId, @RequestParam String type);
}
