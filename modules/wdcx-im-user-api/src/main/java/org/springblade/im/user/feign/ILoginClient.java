package org.springblade.im.user.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.vo.AppUserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 登录相关
 *
 * @author Tyd
 * @date 2021-03-23 11:45
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface ILoginClient {

	String API_PREFIX = "/client";
	String LOGIN = API_PREFIX + "/user-login";

	/**
	 * 登录
	 *
	 * @param loginDTO
	 * @return
	 */
	@PostMapping(LOGIN)
	R<AppUserInfo> login(@RequestBody LoginDTO loginDTO);
}
