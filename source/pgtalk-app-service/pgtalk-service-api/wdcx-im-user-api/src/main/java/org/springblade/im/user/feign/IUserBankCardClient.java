package org.springblade.im.user.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_USER_NAME
)
public interface IUserBankCardClient {

	String API_PREFIX = "/client";
	String sendUserBankCardNotice = API_PREFIX + "/sendUserBankCardNotice";

	@GetMapping(value = sendUserBankCardNotice)
	void sendUserBankCardNotice(
		@RequestParam("userId") Long userId,
		@RequestParam("status") Integer status,
		@RequestParam("messageType") Integer messageType,
		@RequestParam(value = "failureReason",required = false) String failureReason
	);

}
