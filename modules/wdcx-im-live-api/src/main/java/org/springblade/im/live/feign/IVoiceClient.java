package org.springblade.im.live.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.im.live.dto.CreateVoiceChatUserDTO;
import org.springblade.im.live.dto.VoiceUserDTO;
import org.springblade.im.live.enums.ChatStatus;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author Tyd
 * @date 2021/04/27 16:27
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_LIVE_NAME
)
public interface IVoiceClient {

	String API_PREFIX = "/client";
	String sendVoiceNotice = API_PREFIX + "/sendVoiceNotice";
	String createVoiceUser = API_PREFIX + "/createVoiceUser";
	String updateChatStatus = API_PREFIX + "/updateChatStatus";

	/**
	 * 发送声聊消息
	 *
	 * @param userId        用户Id
	 * @param status        状态
	 * @param messageType   消息类型
	 * @param failureReason 失败原因
	 */
	@GetMapping(value = sendVoiceNotice)
	void sendVoiceNotice(
		@RequestParam("userId") Long userId,
		@RequestParam("status") Integer status,
		@RequestParam("messageType") Integer messageType,
		@RequestParam(value = "failureReason", required = false) String failureReason
	);

	@PostMapping(value = createVoiceUser)
	void createVoiceChatUser(@RequestBody CreateVoiceChatUserDTO createVoiceChatUserDTO);

	@GetMapping(value = updateChatStatus)
	void updateChatStatus(@RequestParam Long userId, @RequestParam ChatStatus chatStatus);
}
