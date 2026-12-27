package org.springblade.im.live.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.live.dto.LivingRoomDTO;
import org.springblade.im.live.vo.LiveMessageInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author Tyd
 * @date 2021/04/28 9:12
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_LIVE_NAME
)
public interface ILiveClient {
	String API_PREFIX = "/client";
	String sendLiveAuditNotice = API_PREFIX + "/sendLiveAuditNotice";
	String updateAchievementValue = API_PREFIX + "/updateAchievementValue";
	String GET_LIVE_CLASSIFY_TYPE = API_PREFIX + "/get-live-classify-type";
	String GET_LIVE_ROOM_OPEN_API = API_PREFIX + "/get-live-room-open-api";
	String GET_LIVE_MESSAGE_OPEN_API = API_PREFIX + "/get-live-message-open-api";

	@GetMapping(value = sendLiveAuditNotice)
	void sendLiveAuditNotice(
		@RequestParam("userId") Long userId,
		@RequestParam("status") Integer status,
		@RequestParam(value = "failureReason",required = false) String failureReason,
		@RequestParam("messageType") Integer messageType);

	@GetMapping(value = updateAchievementValue)
    R updateAchievementValue();

	@GetMapping(value = GET_LIVE_CLASSIFY_TYPE)
	R<List<Map<String,Object>>> getLiveClassifyType();

	@PostMapping(value = GET_LIVE_ROOM_OPEN_API)
	R<BladePage<Map<String, Object>>> getLiveRoomOpenApi(@RequestBody LivingRoomDTO livingRoomDTO);

	@PostMapping(value = GET_LIVE_MESSAGE_OPEN_API)
	R<BladePage<LiveMessageInfoVO>> getLiveMessageOpenApi(@RequestBody LiveMessageSearchDTO liveMessageSearchDTO);
}
