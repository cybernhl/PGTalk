package org.springblade.im.push.feign;


import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.push.dto.PushBindDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_PUSH_NAME
)
public interface IPushClient {

	String API_PREFIX = "/client";
	String BIND_PUSH_TOKEN = API_PREFIX + "/bind-push-token";
	String UNBIND_PUSH_TOKEN = API_PREFIX + "/unbind-push-token";
	String SEND_BROADCAST_NOTIFICATION = API_PREFIX + "/send-broadcast-notification";

	/**
	 * 绑定推送token
	 *
	 * @param dto
	 * @return
	 */
	@PostMapping(BIND_PUSH_TOKEN)
	R bind(@RequestBody PushBindDTO dto);
	/**
	 * 解除绑定推送token
	 *
	 * @param dto
	 * @return
	 */
	@PostMapping(UNBIND_PUSH_TOKEN)
	R unBind(@RequestBody PushBindDTO dto);
	/**
	 * 发送广播消息
	 * @param params
	 * @return
	 */
	@PostMapping(SEND_BROADCAST_NOTIFICATION)
	R sendBroadcastNotification(@RequestBody Map<String, String> params);
}
