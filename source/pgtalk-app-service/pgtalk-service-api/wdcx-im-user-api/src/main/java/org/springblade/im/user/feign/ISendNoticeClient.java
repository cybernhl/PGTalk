package org.springblade.im.user.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;


/**
 * 发送通知
 *
 * @author Tyd
 * @date 2021-05-10 16:10
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_USER_NAME
)
public interface ISendNoticeClient {

	String API_PREFIX = "/client";
	String sendTalkMoneyNotification = API_PREFIX + "/sendTalkMoneyNotification";

	/**
	 * 发送通知
	 * @param userId
	 * @param type
	 * @param amount
	 */
	@GetMapping(value = sendTalkMoneyNotification)
	void sendTalkMoneyNotification(@RequestParam("userId") Long userId, @RequestParam("type") Integer type, @RequestParam("amount") BigDecimal amount);
}
